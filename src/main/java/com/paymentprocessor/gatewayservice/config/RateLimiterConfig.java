package com.paymentprocessor.gatewayservice.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.util.StringUtils;

import com.paymentprocessor.gatewayservice.util.ClientIpResolver;

import reactor.core.publisher.Mono;

/**
 * Supplies the key used to bucket rate limits. Limits are enforced <em>per key</em>:
 * an API key if present, otherwise the authenticated JWT subject, otherwise the
 * caller's remote IP as a last-resort bucket for unauthenticated/public traffic.
 */
@Configuration
public class RateLimiterConfig {

    private final String apiKeyHeader;

    public RateLimiterConfig(GatewayProperties properties) {
        this.apiKeyHeader = properties.getApikey().getHeaderName();
    }

    @Bean("apiKeyResolver")
    public KeyResolver apiKeyResolver() {
        return exchange -> {
            String apiKey = exchange.getRequest().getHeaders().getFirst(apiKeyHeader);
            if (StringUtils.hasText(apiKey)) {
                // Bucket by a stable, non-secret identifier derived from the key.
                return Mono.just("apikey:" + Integer.toHexString(apiKey.hashCode()));
            }
            return ReactiveSecurityContextHolder.getContext()
                    .map(ctx -> ctx.getAuthentication())
                    .filter(Authentication::isAuthenticated)
                    .map(auth -> "sub:" + auth.getName())
                    .switchIfEmpty(Mono.fromSupplier(() -> "ip:" + ClientIpResolver.resolve(exchange)));
        };
    }
}
