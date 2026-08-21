package com.paymentprocessor.gatewayservice.security;

import org.springframework.security.core.Authentication;

/**
 * Strategy for pulling the merchant id out of a given kind of {@link Authentication}.
 * New authentication mechanisms (mTLS, a future signed-request scheme, etc.) plug in
 * by adding a new implementation and registering it as a bean - {@link
 * com.paymentprocessor.gatewayservice.filter.HeaderEnrichmentFilter} never needs to
 * change or know about the concrete authentication types involved.
 */
public interface MerchantIdExtractor {

    /** Whether this extractor knows how to read a merchant id from {@code authentication}. */
    boolean supports(Authentication authentication);

    /** Extracts the merchant id. Only called when {@link #supports} returned {@code true}. */
    String extract(Authentication authentication);
}
