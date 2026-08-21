package com.paymentprocessor.gatewayservice.filter;

import java.util.UUID;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import reactor.core.publisher.Mono;

/**
 * Guarantees every request carries a correlation id. If the client supplied one we
 * honour it; otherwise we mint a fresh UUID. The id is forwarded to downstream
 * services and echoed back to the client so a single request can be traced
 * end-to-end across the platform.
 *
 * <p>This is a plain {@link WebFilter} (not a Spring Cloud Gateway {@code GlobalFilter})
 * deliberately: gateway {@code GlobalFilter}s only run for requests that are matched to a
 * configured route, which happens <em>after</em> Spring Security has already authenticated
 * or rejected the request, and never runs at all for locally-handled endpoints such as
 * {@code /actuator/**} or {@code /fallback/**}. Registering as a {@link WebFilter} ordered
 * ahead of the security filter chain ensures every request - authenticated, rejected, or
 * locally handled - gets a correlation id, so error responses and audit trails are never
 * missing one.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter implements WebFilter {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";
    public static final String CORRELATION_ID_ATTR = "correlationId";

    /** Resolves the correlation id for the given exchange, if one has been assigned. */
    public static String resolve(ServerWebExchange exchange) {
        Object attr = exchange.getAttribute(CORRELATION_ID_ATTR);
        if (attr != null) {
            return attr.toString();
        }
        String header = exchange.getRequest().getHeaders().getFirst(CORRELATION_ID_HEADER);
        return header != null ? header : "";
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String correlationId = exchange.getRequest().getHeaders().getFirst(CORRELATION_ID_HEADER);
        if (!StringUtils.hasText(correlationId)) {
            correlationId = UUID.randomUUID().toString();
        }
        final String id = correlationId;

        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                .header(CORRELATION_ID_HEADER, id)
                .build();

        exchange.getAttributes().put(CORRELATION_ID_ATTR, id);
        // Echo to the client before the response commits.
        exchange.getResponse().getHeaders().set(CORRELATION_ID_HEADER, id);

        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }
}
