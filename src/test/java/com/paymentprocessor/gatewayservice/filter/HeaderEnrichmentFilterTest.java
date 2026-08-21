package com.paymentprocessor.gatewayservice.filter;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.web.server.ServerWebExchange;

import com.paymentprocessor.gatewayservice.security.ApiKeyAuthenticationToken;
import com.paymentprocessor.gatewayservice.security.ApiKeyMerchantIdExtractor;
import com.paymentprocessor.gatewayservice.security.JwtMerchantIdExtractor;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class HeaderEnrichmentFilterTest {

    private final HeaderEnrichmentFilter filter =
            new HeaderEnrichmentFilter(List.of(new JwtMerchantIdExtractor(), new ApiKeyMerchantIdExtractor()));

    @Test
    void addsTrustedHeadersFromAnAuthenticatedApiKeyPrincipal() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/x").build());
        ApiKeyAuthenticationToken auth = new ApiKeyAuthenticationToken(
                "merchant-app", "merchant-42",
                List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_MERCHANT")));

        ServerWebExchange[] observed = new ServerWebExchange[1];
        Mono<Void> result = filter.filter(exchange, ex -> {
            observed[0] = ex;
            return Mono.empty();
        }).contextWrite(ReactiveSecurityContextHolder.withSecurityContext(Mono.just(new SecurityContextImpl(auth))));

        StepVerifier.create(result).verifyComplete();

        assertThat(observed[0].getRequest().getHeaders().getFirst(HeaderEnrichmentFilter.USER_ID_HEADER))
                .isEqualTo("merchant-app");
        assertThat(observed[0].getRequest().getHeaders().getFirst(HeaderEnrichmentFilter.MERCHANT_ID_HEADER))
                .isEqualTo("merchant-42");
        assertThat(observed[0].getRequest().getHeaders().getFirst(HeaderEnrichmentFilter.USER_ROLES_HEADER))
                .isEqualTo("ROLE_MERCHANT");
    }

    @Test
    void passesThroughUnchangedWhenNoAuthenticationIsPresent() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/x").build());

        ServerWebExchange[] observed = new ServerWebExchange[1];
        StepVerifier.create(filter.filter(exchange, ex -> {
                    observed[0] = ex;
                    return Mono.empty();
                }))
                .verifyComplete();

        assertThat(observed[0].getRequest().getHeaders().getFirst(HeaderEnrichmentFilter.USER_ID_HEADER)).isNull();
    }
}
