package com.paymentprocessor.gatewayservice.error;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.paymentprocessor.gatewayservice.filter.CorrelationIdFilter;

import reactor.test.StepVerifier;

class ErrorResponseWriterTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ErrorResponseWriter writer = new ErrorResponseWriter(objectMapper);

    @Test
    void producesValidJsonEvenWhenCorrelationIdContainsQuotes() throws Exception {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/x").build());
        // Simulate a maliciously/accidentally crafted client-supplied correlation id.
        exchange.getAttributes().put(CorrelationIdFilter.CORRELATION_ID_ATTR, "abc\", \"injected\":\"true");

        StepVerifier.create(writer.write(exchange, HttpStatus.UNAUTHORIZED, "authentication_required",
                "A valid JWT or API key is required."))
                .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

        byte[] bytes = exchange.getResponse().getBodyAsString().block().getBytes();
        ApiErrorResponse parsed = objectMapper.readValue(bytes, ApiErrorResponse.class);

        assertThat(parsed.error()).isEqualTo("authentication_required");
        assertThat(parsed.correlationId()).isEqualTo("abc\", \"injected\":\"true");
    }
}
