package com.valencia.dataspaces.domain.services;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.logging.Logger;

public class PrivacyAnonymizationService {

    private static final Logger LOGGER = Logger.getLogger(PrivacyAnonymizationService.class.getName());
    private static final String LOCAL_DEVELOPMENT_SALT = "local-dev-only-valencia-dataspaces-salt";

    private final String salt;

    public PrivacyAnonymizationService(String salt) {
        if (salt == null || salt.isBlank()) {
            LOGGER.warning("PRIVACY_SALT is missing. Using a local development fallback; do not use this in production.");
            this.salt = LOCAL_DEVELOPMENT_SALT;
            return;
        }
        this.salt = salt;
    }

    public String hashIdentifier(String rawIdentifier) {
        String normalized = rawIdentifier == null ? "missing" : rawIdentifier.trim().toLowerCase();
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest((salt + "::" + normalized).getBytes(StandardCharsets.UTF_8));
            return "anon-" + HexFormat.of().formatHex(hash).substring(0, 24);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available in this JVM.", exception);
        }
    }
}
