package com.skippit.nausys;

import com.skippit.provider.ProviderGate;
import com.skippit.provider.ProviderGate.Lane;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

@Component
public class NausysClient {
    private static final String GATE_ACCOUNT = "nausys:" + NausysCatalogue.ACCOUNT;
    private static final List<Duration> READ_RETRY_DELAYS = List.of(Duration.ofSeconds(1), Duration.ofSeconds(3));

    private final RestClient restClient;
    private final JsonMapper jsonMapper;
    private final ProviderGate gate;
    private final Map<String, String> credentials;

    public NausysClient(RestClient.Builder restClientBuilder, NausysProperties properties, JsonMapper jsonMapper, ProviderGate gate) {
        this.jsonMapper = jsonMapper;
        this.gate = gate;
        this.restClient = restClientBuilder
                .baseUrl(properties.url().replaceFirst("/catalogue/v6/?$", ""))
                .requestFactory(ClientHttpRequestFactoryBuilder.detect().build(
                        HttpClientSettings.defaults().withTimeouts(Duration.ofSeconds(10), Duration.ofMinutes(2))))
                .build();
        this.credentials = Map.of("username", properties.username(), "password", properties.password());
    }

    public JsonNode readCatalogue(String path, Object... uriVariables) {
        return retried(() -> gate.call(GATE_ACCOUNT, Lane.BACKGROUND, () -> post(path, credentials, JsonNode.class, uriVariables)));
    }

    public <T> T lookup(String path, Map<String, ?> request, Class<T> responseType) {
        return retried(() -> gate.call(GATE_ACCOUNT, Lane.PRIORITY, () -> post(path, withCredentials(request), responseType)));
    }

    public <T> T write(String path, Map<String, ?> request, Class<T> responseType) {
        return gate.call(GATE_ACCOUNT, Lane.PRIORITY, () -> post(path, withCredentials(request), responseType));
    }

    private Map<String, Object> withCredentials(Map<String, ?> request) {
        Map<String, Object> body = new HashMap<>(request);
        body.put("credentials", credentials);
        return body;
    }

    private static <T> T retried(Supplier<T> read) {
        for (Duration delay : READ_RETRY_DELAYS) {
            try {
                return read.get();
            }
            catch (ResourceAccessException | HttpServerErrorException e) {
                pause(delay);
            }
        }
        return read.get();
    }

    private static void pause(Duration delay) {
        try {
            Thread.sleep(delay.toMillis());
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted between Nausys retries", e);
        }
    }

    private <T> T post(String path, Object body, Class<T> responseType, Object... uriVariables) {
        return restClient.post()
                .uri(path, uriVariables)
                .contentType(MediaType.APPLICATION_JSON)
                .body(jsonMapper.writeValueAsString(body))
                .retrieve()
                .body(responseType);
    }
}
