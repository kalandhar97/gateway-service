package com.paymentprocessor.gatewayservice.filter;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class CorrelationIdFilterTest {

    private final CorrelationIdFilter filter = new CorrelationIdFilter();

    @Test
    void mintsAFreshIdWhenClientDidNotSendOne() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/x").build());

        String[] observedByDownstream = new String[1];
        StepVerifier.create(filter.filter(exchange, (ex) -> {
                    observedByDownstream[0] = ex.getRequest().getHeaders()
                            .getFirst(CorrelationIdFilter.CORRELATION_ID_HEADER);
                    return Mono.empty();
                }))
                .verifyComplete();

        assertThat(observedByDownstream[0]).isNotBlank();
        String attr = exchange.getAttribute(CorrelationIdFilter.CORRELATION_ID_ATTR);
        assertThat(attr).isEqualTo(observedByDownstream[0]);
        assertThat(exchange.getResponse().getHeaders().getFirst(CorrelationIdFilter.CORRELATION_ID_HEADER))
                .isEqualTo(observedByDownstream[0]);
    }

    @Test
    void honoursClientSuppliedId() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/x")
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, "client-supplied-id")
                        .build());

        StepVerifier.create(filter.filter(exchange, ex -> Mono.empty())).verifyComplete();

        String attr = exchange.getAttribute(CorrelationIdFilter.CORRELATION_ID_ATTR);
        assertThat(attr).isEqualTo("client-supplied-id");
    }

    @Test
    void resolveReadsAttributeSetByFilter() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/x").build());
        exchange.getAttributes().put(CorrelationIdFilter.CORRELATION_ID_ATTR, "abc-123");

        assertThat(CorrelationIdFilter.resolve((ServerWebExchange) exchange)).isEqualTo("abc-123");
    }

    @Test
    void resolveReturnsEmptyStringWhenNothingSet() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/x").build());

        assertThat(CorrelationIdFilter.resolve((ServerWebExchange) exchange)).isEmpty();
    }
}
