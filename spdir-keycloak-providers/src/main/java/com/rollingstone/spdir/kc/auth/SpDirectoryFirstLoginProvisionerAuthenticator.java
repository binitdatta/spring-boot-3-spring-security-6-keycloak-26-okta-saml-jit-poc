package com.rollingstone.spdir.kc.auth;

import com.rollingstone.spdir.kc.client.ServiceAccountTokenClient;
import com.rollingstone.spdir.kc.client.SpDirectoryApiClient;
import com.rollingstone.spdir.kc.model.UserUpsertRequest;
import com.rollingstone.spdir.kc.model.UserUpsertResponse;
import com.rollingstone.spdir.kc.util.ProviderConfig;
import com.rollingstone.spdir.kc.util.UpsertRequestMapper;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.AuthenticationFlowError;
import org.keycloak.authentication.Authenticator;
import org.keycloak.models.AuthenticatorConfigModel;
import org.keycloak.models.UserModel;

import java.util.Map;

public class SpDirectoryFirstLoginProvisionerAuthenticator implements Authenticator {

    private static final Logger LOG = Logger.getLogger(SpDirectoryFirstLoginProvisionerAuthenticator.class);

    private final ServiceAccountTokenClient tokenClient = new ServiceAccountTokenClient();
    private final SpDirectoryApiClient apiClient = new SpDirectoryApiClient();
    private final UpsertRequestMapper mapper = new UpsertRequestMapper();

    @Override
    public void authenticate(AuthenticationFlowContext context) {

        final AuthenticatorConfigModel cfg = context.getAuthenticatorConfig();
        if (cfg == null) {
            LOG.error("SPDIR first-login: Authenticator config is missing (AuthenticatorConfigModel == null)");
            context.failureChallenge(
                    AuthenticationFlowError.INTERNAL_ERROR,
                    context.form()
                            .setError("SPDIR provisioning configuration is missing")
                            .createErrorPage(Response.Status.INTERNAL_SERVER_ERROR)
            );
            return;
        }

        final boolean failOpen = Boolean.parseBoolean(val(cfg, ProviderConfig.CFG_FAIL_OPEN, "false"));

        try {
            final UserModel user = context.getUser();
            if (user == null) {
                LOG.warnf("SPDIR first-login: context.getUser() is null. failOpen=%s. Flow order issue.", failOpen);
                if (failOpen) {
                    context.success();
                } else {
                    context.failureChallenge(
                            AuthenticationFlowError.INTERNAL_ERROR,
                            context.form()
                                    .setError("User not available for provisioning (flow order issue)")
                                    .createErrorPage(Response.Status.INTERNAL_SERVER_ERROR)
                    );
                }
                return;
            }

            final int timeoutMs = parseInt(val(cfg, ProviderConfig.CFG_TIMEOUT_MS, "3000"), 3000);

            final String clientId  = val(cfg, ProviderConfig.CFG_TOKEN_CLIENT_ID, "sp-directory-sync");
            final String secret    = val(cfg, ProviderConfig.CFG_TOKEN_CLIENT_SECRET, null);
            final String audience  = val(cfg, ProviderConfig.CFG_TOKEN_AUDIENCE, null);

            final String apiBaseUrl = val(cfg, ProviderConfig.CFG_API_BASE_URL, null);
            final String upsertPath = val(cfg, ProviderConfig.CFG_UPSERT_PATH, "/api/users/upsert");

            if (apiBaseUrl == null || apiBaseUrl.isBlank()) throw new IllegalStateException("apiBaseUrl missing");
            if (secret == null || secret.isBlank()) throw new IllegalStateException("tokenClientSecret missing");

            final String externalId = resolveExternalId(user);
            user.setSingleAttribute(ProviderConfig.ATTR_EXTERNAL_ID, externalId);

            // Resolve email robustly (your SPDIR requires it)
            final String email = resolveEmail(user);

            // Helpful debug (dev only). Avoid printing whole token/secret.
            LOG.infof("SPDIR first-login: realm=%s user=%s externalId=%s email=%s apiBaseUrl=%s upsertPath=%s timeoutMs=%s failOpen=%s",
                    context.getRealm().getName(),
                    safe(user.getUsername()),
                    safe(externalId),
                    safe(email),
                    apiBaseUrl,
                    upsertPath,
                    timeoutMs,
                    failOpen
            );

            if (email == null || email.isBlank()) {
                // Print a compact view of attributes to help you identify where Okta mapper stored it.
                logUserAttributes(user);

                if (failOpen) {
                    LOG.warn("SPDIR first-login: email missing but failOpen=true; skipping provisioning.");
                    context.success();
                    return;
                }
                context.getEvent().error("spdir_first_login_missing_email");
                context.failureChallenge(
                        AuthenticationFlowError.INTERNAL_ERROR,
                        context.form()
                                .setError("SPDIR provisioning failed: email is missing in Keycloak user at first-login stage")
                                .createErrorPage(Response.Status.BAD_REQUEST)
                );
                return;
            }

            // Get token
            final String serviceToken = tokenClient.getServiceToken(
                    context.getSession(),
                    context.getRealm(),
                    clientId,
                    secret,
                    audience,
                    timeoutMs
            );

            // Build request (ensure mapper sets req.email = resolved email)
            UserUpsertRequest req = mapper.fromUser(user, externalId);

            // If your mapper does not map email reliably, enforce it here:
            // (Adjust setters/fields to match your DTO.)
            req.email = email;
            if (req.username == null || req.username.isBlank()) {
                req.username = user.getUsername();
            }

            final UserUpsertResponse resp = apiClient.upsert(apiBaseUrl, upsertPath, serviceToken, req, timeoutMs);

            if (resp != null && resp.userId != null) {
                user.setSingleAttribute(ProviderConfig.ATTR_SPDIR_USER_ID, String.valueOf(resp.userId));
                LOG.infof("SPDIR first-login: provisioning success. user=%s spdirUserId=%s",
                        safe(user.getUsername()), resp.userId);
            } else {
                LOG.warnf("SPDIR first-login: upsert succeeded but response.userId was null. user=%s", safe(user.getUsername()));
            }

            context.success();

        } catch (Exception e) {
            LOG.error("SPDIR first-login provisioning failed", e);

            if (failOpen) {
                LOG.warn("SPDIR first-login: failOpen=true; allowing login despite provisioning failure.");
                context.getEvent().error("spdir_first_login_failed_failopen");
                context.success();
                return;
            }

            context.getEvent().error("spdir_first_login_failed");
            context.failureChallenge(
                    AuthenticationFlowError.INTERNAL_ERROR,
                    context.form()
                            .setError("SPDIR provisioning failed: " + safe(e.getMessage()))
                            .createErrorPage(Response.Status.BAD_GATEWAY)
            );
        }
    }

    private static String resolveExternalId(UserModel user) {
        String oktaId = user.getFirstAttribute("oktaUserId");
        if (oktaId != null && !oktaId.isBlank()) return oktaId;
        return user.getId();
    }

    private static String resolveEmail(UserModel user) {
        // 1) canonical
        String email = user.getEmail();
        if (email != null && !email.isBlank()) return email;

        // 2) common attribute name
        email = user.getFirstAttribute("email");
        if (email != null && !email.isBlank()) return email;

        // 3) if your Okta mapper stored it as a custom attribute name, add it here:
        email = user.getFirstAttribute("user.profile.email"); // only if you really used this name
        if (email != null && !email.isBlank()) return email;

        // 4) fallback: username if it looks like an email
        String username = user.getUsername();
        if (username != null && username.contains("@")) return username;

        return null;
    }

    private static void logUserAttributes(UserModel user) {
        try {
            Map<String, java.util.List<String>> attrs = user.getAttributes();
            // Print keys only to avoid huge logs; print a few known ones
            LOG.warnf("SPDIR first-login: user has no email. username=%s email=%s firstName=%s lastName=%s attributeKeys=%s",
                    safe(user.getUsername()),
                    safe(user.getEmail()),
                    safe(user.getFirstName()),
                    safe(user.getLastName()),
                    attrs == null ? "null" : attrs.keySet().toString()
            );
            if (attrs != null) {
                // Helpful spot-checks
                LOG.warnf("SPDIR first-login: attr[email]=%s", attrs.get("email"));
                LOG.warnf("SPDIR first-login: attr[user.profile.email]=%s", attrs.get("user.profile.email"));
                LOG.warnf("SPDIR first-login: attr[login]=%s", attrs.get("login"));
            }
        } catch (Exception e) {
            LOG.warn("SPDIR first-login: failed to log user attributes", e);
        }
    }

    private static String val(AuthenticatorConfigModel cfg, String key, String def) {
        String v = (cfg.getConfig() == null) ? null : cfg.getConfig().get(key);
        return (v == null || v.isBlank()) ? def : v;
    }

    private static int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception ignored) { return def; }
    }

    private static String safe(String s) {
        return (s == null) ? "" : s;
    }

    @Override
    public void action(AuthenticationFlowContext context) {
        context.success();
    }

    @Override
    public boolean requiresUser() {
        return true;
    }

    @Override
    public boolean configuredFor(org.keycloak.models.KeycloakSession session,
                                 org.keycloak.models.RealmModel realm,
                                 UserModel user) {
        return true;
    }

    @Override
    public void setRequiredActions(org.keycloak.models.KeycloakSession session,
                                   org.keycloak.models.RealmModel realm,
                                   UserModel user) { }

    @Override
    public void close() { }
}
