package com.skippit.nausys;

import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

import java.time.Duration;

@Component
public class NausysClient {
    private static final String CATALOGUE_URL = "https://ws.nausys.com/CBMS-external/rest/catalogue/v6";

    private final RestClient restClient;
    private final String credentials;

    public NausysClient(RestClient.Builder restClientBuilder, NausysProperties properties) {
        this.restClient = restClientBuilder
                .baseUrl(CATALOGUE_URL)
                .requestFactory(ClientHttpRequestFactoryBuilder.detect().build(
                        HttpClientSettings.defaults().withTimeouts(Duration.ofSeconds(10), Duration.ofMinutes(2))))
                .build();

        ObjectNode authJson = JsonNodeFactory.instance.objectNode();
        authJson.put("username", properties.username());
        authJson.put("password", properties.password());
        this.credentials = authJson.toString();
    }

    public <T> T post(String path, Class<T> responseType, Object... uriVariables) {
        return restClient.post()
                .uri(path, uriVariables)
                .contentType(MediaType.APPLICATION_JSON)
                .body(credentials)
                .retrieve()
                .body(responseType);
    }
}
