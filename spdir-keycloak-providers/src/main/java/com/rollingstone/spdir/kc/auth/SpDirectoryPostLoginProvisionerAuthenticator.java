package com.rollingstone.spdir.kc.auth;

import com.rollingstone.spdir.kc.client.ServiceAccountTokenClient;
import com.rollingstone.spdir.kc.client.SpDirectoryApiClient;
import com.rollingstone.spdir.kc.model.UserUpsertRequest;
import com.rollingstone.spdir.kc.util.ProviderConfig;
import com.rollingstone.spdir.kc.util.UpsertRequestMapper;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.Authenticator;
import org.keycloak.models.AuthenticatorConfigModel;
import org.keycloak.models.UserModel;

public class SpDirectoryPostLoginProvisionerAuthenticator implements Authenticator {

    private final ServiceAccountTokenClient tokenClient = new ServiceAccountTokenClient();
    private final SpDirectoryApiClient apiClient = new SpDirectoryApiClient();
    private final UpsertRequestMapper mapper = new UpsertRequestMapper();

    @Override
    public void authenticate(AuthenticationFlowContext context) {
        AuthenticatorConfigModel cfg = context.getAuthenticatorConfig();
        if (cfg == null) { context.success(); return; } // allow login if not configured

        try {
            boolean failOpen = Boolean.parseBoolean(val(cfg, ProviderConfig.CFG_FAIL_OPEN, "true"));

            UserModel user = context.getUser();
            if (user == null) { context.success(); return; }

            int timeoutMs = Integer.parseInt(val(cfg, ProviderConfig.CFG_TIMEOUT_MS, "3000"));

            String clientId = val(cfg, ProviderConfig.CFG_TOKEN_CLIENT_ID, "sp-directory-sync");
            String secret   = val(cfg, ProviderConfig.CFG_TOKEN_CLIENT_SECRET, null);
            String audience = val(cfg, ProviderConfig.CFG_TOKEN_AUDIENCE, null);

            if (secret == null || secret.isBlank()) {
                if (failOpen) { context.success(); return; }
                throw new RuntimeException("tokenClientSecret missing");
            }

            String serviceToken = tokenClient.getServiceToken(
                    context.getSession(), context.getRealm(), clientId, secret, audience, timeoutMs);

            String apiBaseUrl = val(cfg, ProviderConfig.CFG_API_BASE_URL, null);
            String upsertPath = val(cfg, ProviderConfig.CFG_UPSERT_PATH, "/api/users/upsert");
            if (apiBaseUrl == null || apiBaseUrl.isBlank()) {
                if (failOpen) { context.success(); return; }
                throw new RuntimeException("apiBaseUrl missing");
            }

            String externalId = user.getFirstAttribute(ProviderConfig.ATTR_EXTERNAL_ID);
            if (externalId == null || externalId.isBlank()) {
                externalId = user.getId();
            }

            UserUpsertRequest req = mapper.fromUser(user, externalId);
            apiClient.upsert(apiBaseUrl, upsertPath, serviceToken, req, timeoutMs);

            context.success();
        } catch (Exception e) {
            boolean failOpen = Boolean.parseBoolean(val(cfg, ProviderConfig.CFG_FAIL_OPEN, "true"));
            if (failOpen) {
                context.success();
            } else {
                context.getEvent().error("spdir_post_login_failed");
                context.failure(org.keycloak.authentication.AuthenticationFlowError.INTERNAL_ERROR);
            }
        }
    }

    private static String val(AuthenticatorConfigModel cfg, String key, String def) {
        String v = cfg.getConfig() == null ? null : cfg.getConfig().get(key);
        return (v == null || v.isBlank()) ? def : v;
    }

    @Override public void action(AuthenticationFlowContext context) { context.success(); }
    @Override public boolean requiresUser() { return true; }
    @Override public boolean configuredFor(org.keycloak.models.KeycloakSession session, org.keycloak.models.RealmModel realm, org.keycloak.models.UserModel user) { return true; }
    @Override public void setRequiredActions(org.keycloak.models.KeycloakSession session, org.keycloak.models.RealmModel realm, org.keycloak.models.UserModel user) {}
    @Override public void close() {}
}
