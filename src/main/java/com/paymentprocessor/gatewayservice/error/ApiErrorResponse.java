package com.paymentprocessor.gatewayservice.error;

/**
 * The single JSON envelope shape returned for every error response the gateway
 * produces, whether raised by Spring Security (authentication/authorization
 * failures) or by any other unhandled exception. Keeping one shape defined in one
 * place means a client only ever has to parse one error contract, and the contract
 * only has to be changed in one place.
 */
public record ApiErrorResponse(
        String error,
        String message,
        int status,
        String path,
        String timestamp,
        String correlationId) {
}
