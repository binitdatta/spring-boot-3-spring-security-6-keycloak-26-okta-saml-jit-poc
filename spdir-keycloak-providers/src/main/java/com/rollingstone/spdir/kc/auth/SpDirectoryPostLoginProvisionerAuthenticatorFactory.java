package com.rollingstone.spdir.kc.auth;

import com.rollingstone.spdir.kc.util.ProviderConfig;
import org.keycloak.Config;
import org.keycloak.authentication.Authenticator;
import org.keycloak.authentication.AuthenticatorFactory;
import org.keycloak.models.AuthenticationExecutionModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;
import org.keycloak.provider.ProviderConfigProperty;

import java.util.ArrayList;
import java.util.List;

public class SpDirectoryPostLoginProvisionerAuthenticatorFactory implements AuthenticatorFactory {

    public static final String ID = "spdir-post-login-provisioner";

    @Override public String getId() { return ID; }

    @Override public String getDisplayType() { return "SP Directory Provisioner (Every Login)"; }

    @Override
    public String getReferenceCategory() {
        return "spdir";
    }

    @Override public String getHelpText() { return "Upserts user into SP Directory during Post Broker Login (every login)."; }

    @Override public boolean isConfigurable() { return true; }

    @Override public boolean isUserSetupAllowed() { return false; }

    @Override
    public AuthenticationExecutionModel.Requirement[] getRequirementChoices() {
        return new AuthenticationExecutionModel.Requirement[] {
                AuthenticationExecutionModel.Requirement.REQUIRED,
                AuthenticationExecutionModel.Requirement.DISABLED
        };
    }

    @Override
    public List<ProviderConfigProperty> getConfigProperties() {
        List<ProviderConfigProperty> props = new ArrayList<>();
        props.add(prop(ProviderConfig.CFG_API_BASE_URL, "API Base URL",
                "Base URL of SP Directory API (e.g. http://localhost:8334)", ProviderConfigProperty.STRING_TYPE, null));
        props.add(prop(ProviderConfig.CFG_UPSERT_PATH, "Upsert Path",
                "Upsert endpoint path (e.g. /api/users/upsert)", ProviderConfigProperty.STRING_TYPE, "/api/users/upsert"));
        props.add(prop(ProviderConfig.CFG_TOKEN_CLIENT_ID, "Token Client ID",
                "Client used for client_credentials (e.g. sp-directory-sync)", ProviderConfigProperty.STRING_TYPE, "sp-directory-sync"));
        props.add(prop(ProviderConfig.CFG_TOKEN_CLIENT_SECRET, "Token Client Secret",
                "Client secret for token client", ProviderConfigProperty.PASSWORD, null));
        props.add(prop(ProviderConfig.CFG_TIMEOUT_MS, "HTTP Timeout (ms)",
                "Timeout for token + API calls", ProviderConfigProperty.STRING_TYPE, "3000"));
        props.add(prop(ProviderConfig.CFG_FAIL_OPEN, "Fail Open",
                "If true, allow login even if provisioning fails", ProviderConfigProperty.BOOLEAN_TYPE, "true"));
        return props;
    }

    private static ProviderConfigProperty prop(String name, String label, String help, String type, String def) {
        ProviderConfigProperty p = new ProviderConfigProperty();
        p.setName(name);
        p.setLabel(label);
        p.setHelpText(help);
        p.setType(type);
        p.setDefaultValue(def);
        return p;
    }

    @Override public Authenticator create(KeycloakSession session) {
        return new SpDirectoryPostLoginProvisionerAuthenticator();
    }

    @Override public void init(Config.Scope config) {}
    @Override public void postInit(KeycloakSessionFactory factory) {}
    @Override public void close() {}
}
