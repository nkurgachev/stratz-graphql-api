package io.github.nkurgachev.stratz.client;

import io.github.nkurgachev.stratz.client.exception.StratzAuthException;
import io.github.nkurgachev.stratz.client.exception.StratzGraphQLException;
import io.github.nkurgachev.stratz.client.exception.StratzRateLimitException;
import io.github.nkurgachev.stratz.client.exception.StratzServerException;
import io.github.nkurgachev.stratz.client.exception.base.StratzApiException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * Base GraphQL client for Stratz API.
 *
 * Translates HTTP and GraphQL errors into typed exceptions:
 * - 401 → {@link StratzAuthException}
 * - 429 → {@link StratzRateLimitException}
 * - 5xx → {@link StratzServerException}
 * - GraphQL errors in response body → {@link StratzGraphQLException}
 * - Other failures → {@link StratzApiException}
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StratzGraphQLClient {

    private final StratzClientConfig config;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public JsonNode executeQuery(String query, Map<String, Object> variables) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(config.getToken());
        headers.set("User-Agent", "STRATZ_API");

        Map<String, Object> body = new HashMap<>();
        body.put("query", query);
        if (variables != null && !variables.isEmpty()) {
            body.put("variables", variables);
        }

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        log.debug("Executing GraphQL query to Stratz API");

        try {
            String response = restTemplate.postForObject(
                    config.getBaseUrl() + "/graphql",
                    request,
                    String.class);

            JsonNode jsonNode = objectMapper.readTree(response);

            if (jsonNode.has("errors")) {
                log.error("GraphQL errors: {}", jsonNode.get("errors"));
                throw new StratzGraphQLException("GraphQL query failed: " + jsonNode.get("errors"));
            }

            return jsonNode.get("data");
        } catch (StratzApiException e) {
            // Re-throw typed exceptions as-is (e.g. StratzGraphQLException from above)
            throw e;
        } catch (HttpClientErrorException e) {
            throw translateClientError(e);
        } catch (HttpServerErrorException e) {
            log.error("Stratz API server error: {} {}", e.getStatusCode(), e.getStatusText(), e);
            throw new StratzServerException("Stratz API server error: " + e.getStatusCode(), e);
        } catch (Exception e) {
            log.error("Failed to execute GraphQL query", e);
            throw new StratzApiException("Failed to execute GraphQL query", e);
        }
    }

    private StratzApiException translateClientError(HttpClientErrorException e) {
        int statusCode = e.getStatusCode().value();

        if (statusCode == 401) {
            log.error("Stratz API authentication failed (401)", e);
            return new StratzAuthException("Stratz API authentication failed: invalid or missing token", e);
        }
        if (statusCode == 429) {
            log.warn("Stratz API rate limit exceeded (429)", e);
            return new StratzRateLimitException("Stratz API rate limit exceeded", e);
        }

        log.error("Stratz API client error: {} {}", e.getStatusCode(), e.getStatusText(), e);
        return new StratzApiException("Stratz API client error: " + e.getStatusCode(), e);
    }
}
