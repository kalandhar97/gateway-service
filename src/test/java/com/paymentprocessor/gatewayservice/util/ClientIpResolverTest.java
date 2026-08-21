package com.paymentprocessor.gatewayservice.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetSocketAddress;

import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;

class ClientIpResolverTest {

    @Test
    void prefersFirstAddressInXForwardedFor() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/")
                        .header("X-Forwarded-For", "203.0.113.5, 10.0.0.1")
                        .build());

        assertThat(ClientIpResolver.resolve(exchange)).isEqualTo("203.0.113.5");
    }

    @Test
    void fallsBackToRemoteAddressWhenHeaderMissing() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/")
                        .remoteAddress(new InetSocketAddress("192.168.1.10", 5555))
                        .build());

        assertThat(ClientIpResolver.resolve(exchange)).isEqualTo("192.168.1.10");
    }

    @Test
    void fallsBackToUnknownWhenNeitherAvailable() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/").build());

        assertThat(ClientIpResolver.resolve(exchange)).isEqualTo("unknown");
    }
}
