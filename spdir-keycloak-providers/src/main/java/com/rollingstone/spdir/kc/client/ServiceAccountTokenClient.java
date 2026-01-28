//package com.rollingstone.spdir.kc.client;
//
//import org.keycloak.OAuth2Constants;
//import org.keycloak.models.KeycloakSession;
//import org.keycloak.models.RealmModel;
//
//import java.net.URI;
//import java.net.http.HttpClient;
//import java.net.http.HttpRequest;
//import java.net.http.HttpResponse;
//import java.time.Duration;
//
//public class ServiceAccountTokenClient {
//
//    private final HttpClient http = HttpClient.newHttpClient();
//
//    public String getServiceToken(KeycloakSession session,
//                                  RealmModel realm,
//                                  String clientId,
//                                  String clientSecret,
//                                  int timeoutMs) {
//
//        URI base = session.getContext().getUri().getBaseUri();
//        URI tokenUri = base.resolve("/realms/" + realm.getName() + "/protocol/openid-connect/token");
//
//        String form = "grant_type=" + OAuth2Constants.CLIENT_CREDENTIALS
//                + "&client_id=" + urlEncode(clientId)
//                + "&client_secret=" + urlEncode(clientSecret);
//
//        HttpRequest req = HttpRequest.newBuilder()
//                .uri(tokenUri)
//                .header("Content-Type", "application/x-www-form-urlencoded")
//                .timeout(Duration.ofMillis(timeoutMs))
//                .POST(HttpRequest.BodyPublishers.ofString(form))
//                .build();
//
//        try {
//            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
//            if (resp.statusCode() != 200) {
//                throw new RuntimeException("Token endpoint failed: HTTP " + resp.statusCode() + " body=" + resp.body());
//            }
//            String token = extractJsonString(resp.body(), "access_token");
//            if (token == null || token.isBlank()) {
//                throw new RuntimeException("access_token missing in token response: " + resp.body());
//            }
//            return token;
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to fetch service token", e);
//        }
//    }
//
//    private static String urlEncode(String s) {
//        return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8);
//    }
//
//    private static String extractJsonString(String json, String key) {
//        String needle = "\"" + key + "\":";
//        int i = json.indexOf(needle);
//        if (i < 0) return null;
//        int start = json.indexOf('"', i + needle.length());
//        if (start < 0) return null;
//        int end = json.indexOf('"', start + 1);
//        if (end < 0) return null;
//        return json.substring(start + 1, end);
//    }
//}

package com.rollingstone.spdir.kc.client;

import org.keycloak.OAuth2Constants;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ServiceAccountTokenClient {

    private final HttpClient http = HttpClient.newHttpClient();

    /**
     * Backward-compatible method (no audience).
     */
    public String getServiceToken(KeycloakSession session,
                                  RealmModel realm,
                                  String clientId,
                                  String clientSecret,
                                  int timeoutMs) {
        return getServiceToken(session, realm, clientId, clientSecret, null, timeoutMs);
    }

    /**
     * If your IdP/Token endpoint supports audience (some setups do), you may pass it;
     * otherwise pass null/blank and it will be omitted.
     */
    public String getServiceToken(KeycloakSession session,
                                  RealmModel realm,
                                  String clientId,
                                  String clientSecret,
                                  String audience,
                                  int timeoutMs) {

        URI base = session.getContext().getUri().getBaseUri();
        URI tokenUri = base.resolve("/realms/" + realm.getName() + "/protocol/openid-connect/token");

        StringBuilder form = new StringBuilder();
        form.append("grant_type=").append(urlEncode(OAuth2Constants.CLIENT_CREDENTIALS));
        form.append("&client_id=").append(urlEncode(clientId));
        form.append("&client_secret=").append(urlEncode(clientSecret));

        // Optional parameter; only include if configured
        if (audience != null && !audience.isBlank()) {
            form.append("&audience=").append(urlEncode(audience));
        }

        HttpRequest req = HttpRequest.newBuilder()
                .uri(tokenUri)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .timeout(Duration.ofMillis(timeoutMs))
                .POST(HttpRequest.BodyPublishers.ofString(form.toString()))
                .build();

        try {
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() != 200) {
                throw new RuntimeException("Token endpoint failed: HTTP " + resp.statusCode() + " body=" + resp.body());
            }
            String token = extractJsonString(resp.body(), "access_token");
            if (token == null || token.isBlank()) {
                throw new RuntimeException("access_token missing in token response: " + resp.body());
            }
            return token;
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch service token", e);
        }
    }

    private static String urlEncode(String s) {
        return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8);
    }

    /**
     * Lightweight JSON extraction (sufficient for simple token responses).
     * If you prefer, replace with Jackson parsing.
     */
    private static String extractJsonString(String json, String key) {
        String needle = "\"" + key + "\":";
        int i = json.indexOf(needle);
        if (i < 0) return null;
        int start = json.indexOf('"', i + needle.length());
        if (start < 0) return null;
        int end = json.indexOf('"', start + 1);
        if (end < 0) return null;
        return json.substring(start + 1, end);
    }
}
