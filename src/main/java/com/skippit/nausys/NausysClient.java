package com.skippit.nausys;

import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Component
public class NausysClient {
    private final RestClient restClient;
    private final JsonMapper jsonMapper;
    private final Map<String, String> credentials;

    public NausysClient(RestClient.Builder restClientBuilder, NausysProperties properties, JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
        this.restClient = restClientBuilder
                .baseUrl(properties.url().replaceFirst("/catalogue/v6/?$", ""))
                .requestFactory(ClientHttpRequestFactoryBuilder.detect().build(
                        HttpClientSettings.defaults().withTimeouts(Duration.ofSeconds(10), Duration.ofMinutes(2))))
                .build();
        this.credentials = Map.of("username", properties.username(), "password", properties.password());
    }

    public <T> T read(String path, Class<T> responseType, Object... uriVariables) {
        return post(path, credentials, responseType, uriVariables);
    }

    public <T> T request(String path, Map<String, ?> request, Class<T> responseType) {
        Map<String, Object> body = new HashMap<>(request);
        body.put("credentials", credentials);
        return post(path, body, responseType);
    }

    // synchronized: Nausys refuses parallel calls from one account
    private synchronized <T> T post(String path, Object body, Class<T> responseType, Object... uriVariables) {
        return restClient.post()
                .uri(path, uriVariables)
                .contentType(MediaType.APPLICATION_JSON)
                .body(jsonMapper.writeValueAsString(body))
                .retrieve()
                .body(responseType);
    }
}
