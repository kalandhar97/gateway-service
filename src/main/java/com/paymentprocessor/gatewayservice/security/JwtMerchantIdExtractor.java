package com.paymentprocessor.gatewayservice.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/** Reads the {@code merchant_id} claim carried by a validated JWT. */
@Component
public class JwtMerchantIdExtractor implements MerchantIdExtractor {

    @Override
    public boolean supports(Authentication authentication) {
        return authentication instanceof JwtAuthenticationToken;
    }

    @Override
    public String extract(Authentication authentication) {
        Jwt jwt = ((JwtAuthenticationToken) authentication).getToken();
        Object claim = jwt.getClaims().get("merchant_id");
        return claim != null ? String.valueOf(claim) : null;
    }
}
