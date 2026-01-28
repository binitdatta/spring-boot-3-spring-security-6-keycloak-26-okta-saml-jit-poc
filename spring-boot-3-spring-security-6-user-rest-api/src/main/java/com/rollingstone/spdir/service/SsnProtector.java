package com.rollingstone.spdir.service;


import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class SsnProtector {
    public String protect(String rawSsn) {
        if (rawSsn == null || rawSsn.isBlank()) return null;
        // Placeholder only; replace with KMS-backed encryption or tokenization
        return Base64.getEncoder().encodeToString(rawSsn.getBytes(StandardCharsets.UTF_8));
    }
}
