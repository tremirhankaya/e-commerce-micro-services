package com.example.order.service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {


    private ExchangeFilterFunction bearerTokenFilter() {
        return (clientRequest, next) -> {
            var authentication = SecurityContextHolder.getContext().getAuthentication();

            String tokenValue = null;
            if (authentication instanceof JwtAuthenticationToken) {
                tokenValue = ((JwtAuthenticationToken) authentication).getToken().getTokenValue();
            }

            if (tokenValue == null) {
                return next.exchange(clientRequest);
            }

            ClientRequest authorizedRequest = ClientRequest.from(clientRequest)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenValue)
                    .build();

            return next.exchange(authorizedRequest);
        };
    }

    @Bean(name = "customerClient")
    public WebClient customerClient(@Value("${customer.service.base-url}") String baseUrl) {
        return WebClient.builder()
                .baseUrl(baseUrl)
                .filter(bearerTokenFilter())
                .build();
    }

    @Bean(name = "productClient")
    public WebClient productClient(@Value("${product.service.base-url}") String baseUrl) {
        return WebClient.builder()
                .baseUrl(baseUrl)
                .filter(bearerTokenFilter())
                .build();
    }
}