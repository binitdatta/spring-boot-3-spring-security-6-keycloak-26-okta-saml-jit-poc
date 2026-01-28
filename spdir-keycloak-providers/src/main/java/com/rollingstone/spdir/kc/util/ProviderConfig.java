package com.rollingstone.spdir.kc.util;

public final class ProviderConfig {
    private ProviderConfig() {}

    // Config keys
    public static final String CFG_API_BASE_URL = "apiBaseUrl"; // e.g. http://localhost:8334
    public static final String CFG_UPSERT_PATH  = "upsertPath";  // e.g. /api/users/upsert
    public static final String CFG_TOKEN_CLIENT_ID = "tokenClientId";       // sp-directory-sync
    public static final String CFG_TOKEN_CLIENT_SECRET = "tokenClientSecret";
    public static final String CFG_TOKEN_AUDIENCE = "tokenAudience";        // optional
    public static final String CFG_TIMEOUT_MS = "timeoutMs";                // e.g. 3000
    public static final String CFG_FAIL_OPEN = "failOpen";                  // true/false

    // User attribute keys to persist correlation
    public static final String ATTR_SPDIR_USER_ID = "spdir.userId";          // store returned ID
    public static final String ATTR_EXTERNAL_ID   = "spdir.externalId";      // store upstream id
}
