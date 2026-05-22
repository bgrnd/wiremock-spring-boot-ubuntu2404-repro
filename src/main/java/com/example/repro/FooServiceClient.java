package com.example.repro;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class FooServiceClient {

    private final FooServiceProperties properties;
    private final WebClient webClient;

    public FooServiceClient(FooServiceProperties properties, WebClient.Builder webClientBuilder) {
        this.properties = properties;
        this.webClient = webClientBuilder.build();
    }

    public String getGreeting() {
        String uri = UriComponentsBuilder.fromUriString(properties.getUrl())
                .path("/v1/greeting")
                .toUriString();
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
}
