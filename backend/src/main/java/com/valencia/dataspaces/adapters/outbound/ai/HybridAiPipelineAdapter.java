package com.valencia.dataspaces.adapters.outbound.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.valencia.dataspaces.adapters.outbound.monitoring.DemoMetricsAdapter;
import com.valencia.dataspaces.domain.models.DataSpaceRecord;
import com.valencia.dataspaces.domain.services.PrivacyAnonymizationService;
import com.valencia.dataspaces.ports.outbound.AliaLegalValidatorPort;
import com.valencia.dataspaces.ports.outbound.SemanticTransmuterPort;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class HybridAiPipelineAdapter implements SemanticTransmuterPort, AliaLegalValidatorPort {

    private static final Logger LOGGER = Logger.getLogger(HybridAiPipelineAdapter.class.getName());

    private final ObjectMapper objectMapper;
    private final PrivacyAnonymizationService privacyAnonymizationService;
    private final DemoMetricsAdapter metricsAdapter;
    private final RestClient restClient;
    private final String groqApiKey;
    private final String groqModel;
    private final String groqEndpoint;
    private final String aliaApiKey;
    private final String aliaEndpoint;

    public HybridAiPipelineAdapter(
            ObjectMapper objectMapper,
            PrivacyAnonymizationService privacyAnonymizationService,
            DemoMetricsAdapter metricsAdapter,
            @Value("${app.ai.groq.api-key:}") String groqApiKey,
            @Value("${app.ai.groq.model:llama-3.1-8b-instant}") String groqModel,
            @Value("${app.ai.groq.endpoint:https://api.groq.com/openai/v1/chat/completions}") String groqEndpoint,
            @Value("${app.ai.alia.api-key:}") String aliaApiKey,
            @Value("${app.ai.alia.endpoint:}") String aliaEndpoint
    ) {
        this.objectMapper = objectMapper;
        this.privacyAnonymizationService = privacyAnonymizationService;
        this.metricsAdapter = metricsAdapter;
        this.restClient = RestClient.builder().build();
        this.groqApiKey = groqApiKey;
        this.groqModel = groqModel;
        this.groqEndpoint = groqEndpoint;
        this.aliaApiKey = aliaApiKey;
        this.aliaEndpoint = aliaEndpoint;
    }

    @Override
    public DataSpaceRecord transmuteRawPayload(String rawJson) {
        Instant startedAt = Instant.now();
        String semanticPayload = tryGroqTransmutation(rawJson).orElseGet(() -> localSemanticFallback(rawJson));
        metricsAdapter.recordGroqLatency(Duration.between(startedAt, Instant.now()).toMillis());

        return new DataSpaceRecord(
                "urn:ngsi-ld:DeliveryFlow:" + UUID.randomUUID(),
                "DeliveryFlow",
                privacyAnonymizationService.hashIdentifier(rawJson),
                semanticPayload,
                Instant.now()
        );
    }

    @Override
    public String redactAndValidate(String semanticPayload) {
        Instant startedAt = Instant.now();
        String redactedPayload = tryAliaValidation(semanticPayload).orElseGet(() -> localPrivacyFallback(semanticPayload));
        metricsAdapter.recordAliaLatency(Duration.between(startedAt, Instant.now()).toMillis());
        return redactedPayload;
    }

    private Optional<String> tryGroqTransmutation(String rawJson) {
        if (groqApiKey == null || groqApiKey.isBlank()) {
            return Optional.empty();
        }
        try {
            ObjectNode request = objectMapper.createObjectNode();
            request.put("model", groqModel);
            ArrayNode messages = request.putArray("messages");
            messages.addObject()
                    .put("role", "system")
                    .put("content", "Normalize urban logistics JSON into a concise FIWARE NGSI-LD style DeliveryFlow entity. Return JSON only.");
            messages.addObject()
                    .put("role", "user")
                    .put("content", rawJson);

            String response = restClient.post()
                    .uri(groqEndpoint)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + groqApiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request.toString())
                    .retrieve()
                    .body(String.class);

            JsonNode responseJson = objectMapper.readTree(response);
            String content = responseJson.at("/choices/0/message/content").asText();
            return content == null || content.isBlank() ? Optional.empty() : Optional.of(content);
        } catch (Exception exception) {
            LOGGER.log(Level.WARNING, "Groq adapter failed. Falling back to deterministic local transmutation.", exception);
            return Optional.empty();
        }
    }

    private Optional<String> tryAliaValidation(String semanticPayload) {
        if (aliaApiKey == null || aliaApiKey.isBlank() || aliaEndpoint == null || aliaEndpoint.isBlank()) {
            return Optional.empty();
        }
        try {
            ObjectNode request = objectMapper.createObjectNode();
            request.put("inputs", "Redact PII and validate GDPR-style privacy compliance for this logistics data-space payload: " + semanticPayload);

            String response = restClient.post()
                    .uri(aliaEndpoint)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + aliaApiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request.toString())
                    .retrieve()
                    .body(String.class);
            return response == null || response.isBlank() ? Optional.empty() : Optional.of(response);
        } catch (Exception exception) {
            LOGGER.log(Level.WARNING, "ALIA adapter failed. Falling back to deterministic local privacy validation.", exception);
            return Optional.empty();
        }
    }

    private String localSemanticFallback(String rawJson) {
        ObjectNode entity = objectMapper.createObjectNode();
        entity.put("id", "urn:ngsi-ld:DeliveryFlow:" + UUID.randomUUID());
        entity.put("type", "DeliveryFlow");
        entity.put("dataProvider", privacyAnonymizationService.hashIdentifier(rawJson));
        entity.put("schema", "FIWARE Smart Data Models inspired logistics payload");
        entity.put("processingMode", "LOCAL_DETERMINISTIC_FALLBACK");
        entity.set("location", geoProperty(39.4699, -0.3763));
        try {
            entity.set("rawSource", objectMapper.readTree(rawJson));
            return objectMapper.writeValueAsString(entity);
        } catch (Exception exception) {
            entity.put("rawSourceText", rawJson == null ? "" : rawJson);
            try {
                return objectMapper.writeValueAsString(entity);
            } catch (Exception serializationException) {
                return "{\"type\":\"DeliveryFlow\",\"processingMode\":\"LOCAL_DETERMINISTIC_FALLBACK\"}";
            }
        }
    }

    private String localPrivacyFallback(String semanticPayload) {
        String redacted = semanticPayload == null ? "" : semanticPayload
                .replaceAll("(?i)[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}", "[email-redactado]")
                .replaceAll("\\b\\d{4}\\s?[A-Z]{3}\\b", "[matricula-redactada]")
                .replaceAll("(?i)\"(driverId|plateNumber|operatorId)\"\\s*:\\s*\"[^\"]+\"", "\"$1\":\"[identificador-hasheado]\"");
        try {
            JsonNode node = objectMapper.readTree(redacted);
            ObjectNode object = node.isObject() ? (ObjectNode) node.deepCopy() : objectMapper.createObjectNode().put("payload", redacted);
            object.put("privacyStatus", "PII_REDACTED_LOCAL_FALLBACK");
            object.put("legalBasis", "Demo anonymized logistics data-space flow");
            return objectMapper.writeValueAsString(object);
        } catch (Exception exception) {
            ObjectNode object = objectMapper.createObjectNode();
            object.put("payload", redacted);
            object.put("privacyStatus", "PII_REDACTED_LOCAL_FALLBACK");
            object.put("legalBasis", "Demo anonymized logistics data-space flow");
            try {
                return objectMapper.writeValueAsString(object);
            } catch (Exception serializationException) {
                return "{\"privacyStatus\":\"PII_REDACTED_LOCAL_FALLBACK\"}";
            }
        }
    }

    private ObjectNode geoProperty(double latitude, double longitude) {
        ObjectNode geo = objectMapper.createObjectNode();
        geo.put("type", "GeoProperty");
        ObjectNode value = geo.putObject("value");
        value.put("type", "Point");
        ArrayNode coordinates = value.putArray("coordinates");
        coordinates.add(longitude);
        coordinates.add(latitude);
        return geo;
    }
}
