package com.paymentprocessor.gatewayservice.error;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.paymentprocessor.gatewayservice.filter.CorrelationIdFilter;

import reactor.core.publisher.Mono;

/**
 * Renders the gateway's single {@link ApiErrorResponse} JSON envelope directly onto
 * a {@link ServerWebExchange}. Used by components that run outside the functional
 * {@code ServerResponse} model (e.g. Spring Security's entry point / access-denied
 * handlers) so every error path - security or otherwise - produces byte-for-byte
 * consistent, correctly-escaped JSON instead of hand-built strings.
 */
@Component
public class ErrorResponseWriter {

    private final ObjectMapper objectMapper;

    public ErrorResponseWriter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Mono<Void> write(ServerWebExchange exchange, HttpStatus status, String error, String message) {
        ApiErrorResponse body = new ApiErrorResponse(
                error,
                message,
                status.value(),
                exchange.getRequest().getPath().value(),
                Instant.now().toString(),
                CorrelationIdFilter.resolve(exchange));

        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(body);
        } catch (JsonProcessingException e) {
            // Should be unreachable for this record, but never let serialization failure
            // itself leak an unstructured/raw error to the client.
            bytes = "{\"error\":\"internal_error\",\"message\":\"error serialization failed\"}"
                    .getBytes(StandardCharsets.UTF_8);
        }

        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }
}
