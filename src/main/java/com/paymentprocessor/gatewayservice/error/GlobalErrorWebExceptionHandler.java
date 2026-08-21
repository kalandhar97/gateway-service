package com.paymentprocessor.gatewayservice.error;

import java.time.Instant;
import java.util.Map;

import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.autoconfigure.web.reactive.error.AbstractErrorWebExceptionHandler;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.reactive.error.ErrorAttributes;
import org.springframework.context.ApplicationContext;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerCodecConfigurer;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.paymentprocessor.gatewayservice.filter.CorrelationIdFilter;

import reactor.core.publisher.Mono;

/**
 * Renders every unhandled error as a consistent JSON envelope, so clients never see
 * raw stack traces or downstream error pages. Ordered ahead of the default handler.
 */
@Component
@Order(-2)
public class GlobalErrorWebExceptionHandler extends AbstractErrorWebExceptionHandler {

    public GlobalErrorWebExceptionHandler(ErrorAttributes errorAttributes,
            WebProperties webProperties,
            ApplicationContext applicationContext,
            ServerCodecConfigurer codecConfigurer) {
        super(errorAttributes, webProperties.getResources(), applicationContext);
        super.setMessageWriters(codecConfigurer.getWriters());
        super.setMessageReaders(codecConfigurer.getReaders());
    }

    @Override
    protected RouterFunction<ServerResponse> getRoutingFunction(ErrorAttributes errorAttributes) {
        return RouterFunctions.route(request -> true, this::renderError);
    }

    private Mono<ServerResponse> renderError(ServerRequest request) {
        Map<String, Object> attrs = getErrorAttributes(request,
                ErrorAttributeOptions.of(ErrorAttributeOptions.Include.MESSAGE));

        int statusCode = (int) attrs.getOrDefault("status", 500);
        HttpStatus status = HttpStatus.resolve(statusCode);
        if (status == null) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        ApiErrorResponse body = new ApiErrorResponse(
                status.getReasonPhrase().toLowerCase().replace(' ', '_'),
                String.valueOf(attrs.getOrDefault("message", "Unexpected error")),
                status.value(),
                String.valueOf(attrs.getOrDefault("path", request.path())),
                String.valueOf(attrs.getOrDefault("timestamp", Instant.now().toString())),
                correlationId(request));

        return ServerResponse.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body);
    }

    /** {@link ServerRequest#attributes()} is backed by the underlying exchange's attribute
     * map, so this reflects the id assigned by {@link CorrelationIdFilter} even though this
     * handler only has a {@link ServerRequest}, not the raw exchange. */
    private String correlationId(ServerRequest request) {
        return request.attribute(CorrelationIdFilter.CORRELATION_ID_ATTR)
                .map(String::valueOf)
                .orElseGet(() -> {
                    String header = request.headers().firstHeader(CorrelationIdFilter.CORRELATION_ID_HEADER);
                    return header != null ? header : "";
                });
    }
}
