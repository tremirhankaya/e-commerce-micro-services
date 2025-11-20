package com.example.order.service.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class ProductStockClient {

    @Qualifier("productClient")
    private final WebClient productClient;

    public int getAvailableStock(Long productId) {
        return productClient.get()
                .uri(uriBuilder -> uriBuilder.path("/api/products/{id}/stock").build(productId))
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, r -> r.createException().flatMap(Mono::error))
                .onStatus(HttpStatusCode::is5xxServerError, r -> r.createException().flatMap(Mono::error))
                .bodyToMono(Integer.class)
                .blockOptional()
                .orElseThrow(() -> new IllegalStateException("Empty stock response"));
    }
    public void decreaseStock(Long productId, int qty) {
        productClient.patch()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/products/{id}/stock/decrease")
                        .queryParam("qty", qty)
                        .build(productId))
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, r -> r.createException().flatMap(Mono::error))
                .onStatus(HttpStatusCode::is5xxServerError, r -> r.createException().flatMap(Mono::error))
                .toBodilessEntity()
                .block();
    }

    public void increaseStock(Long productId, int qty) {
        productClient.patch()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/products/{id}/stock/increase")
                        .queryParam("qty", qty)
                        .build(productId))
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, r -> r.createException().flatMap(Mono::error))
                .onStatus(HttpStatusCode::is5xxServerError, r -> r.createException().flatMap(Mono::error))
                .toBodilessEntity()
                .block();
    }

}
