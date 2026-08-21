package com.paymentprocessor.gatewayservice.security;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/** Reads the merchant id resolved when the presented API key was validated. */
@Component
public class ApiKeyMerchantIdExtractor implements MerchantIdExtractor {

    @Override
    public boolean supports(Authentication authentication) {
        return authentication instanceof ApiKeyAuthenticationToken;
    }

    @Override
    public String extract(Authentication authentication) {
        return ((ApiKeyAuthenticationToken) authentication).getMerchantId();
    }
}
