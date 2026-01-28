package com.rollingstone.spdir.kc.client;

import com.rollingstone.spdir.kc.model.UserUpsertRequest;
import com.rollingstone.spdir.kc.model.UserUpsertResponse;
import com.rollingstone.spdir.kc.util.Json;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class SpDirectoryApiClient {

    private final HttpClient http = HttpClient.newHttpClient();

    public UserUpsertResponse upsert(String apiBaseUrl,
                                     String upsertPath,
                                     String bearerToken,
                                     UserUpsertRequest payload,
                                     int timeoutMs) {

        String url = normalize(apiBaseUrl) + normalizePath(upsertPath);
        String json = Json.toJson(payload);

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofMillis(timeoutMs))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + bearerToken)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        try {
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                return Json.fromJson(resp.body(), UserUpsertResponse.class);
            }
            throw new RuntimeException("SPDIR upsert failed: HTTP " + resp.statusCode() + " body=" + resp.body());
        } catch (Exception e) {
            throw new RuntimeException("SPDIR upsert call failed", e);
        }
    }

    private static String normalize(String base) {
        if (base.endsWith("/")) return base.substring(0, base.length() - 1);
        return base;
    }

    private static String normalizePath(String p) {
        if (p == null || p.isBlank()) return "";
        return p.startsWith("/") ? p : "/" + p;
    }
}
