package com.paymentprocessor.gatewayservice.audit;

/**
 * Abstraction over "how audit events are shipped off the gateway". Consumers (such
 * as {@link com.paymentprocessor.gatewayservice.filter.AuditFilter}) depend on this
 * interface rather than a concrete transport, so the delivery mechanism can change
 * (e.g. HTTP today, a message broker tomorrow) - or be swapped for a test double -
 * without touching any caller.
 */
public interface AuditEventPublisher {

    /** Fire-and-forget publish; implementations must not block or throw. */
    void publish(AuditEvent event);
}
