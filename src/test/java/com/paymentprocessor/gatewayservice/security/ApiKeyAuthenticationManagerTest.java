package com.paymentprocessor.gatewayservice.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import com.paymentprocessor.gatewayservice.config.GatewayProperties;

import reactor.test.StepVerifier;

class ApiKeyAuthenticationManagerTest {

    private GatewayProperties propertiesWithOneKey() {
        GatewayProperties properties = new GatewayProperties();
        GatewayProperties.ApiKey.Entry entry = new GatewayProperties.ApiKey.Entry();
        entry.setKey("valid-key-123");
        entry.setPrincipal("merchant-app");
        entry.setMerchantId("merchant-42");
        entry.setRoles(List.of("MERCHANT"));
        properties.getApikey().setKeys(List.of(entry));
        return properties;
    }

    @Test
    void authenticatesAKnownKeyAndAttachesRolesAndMerchant() {
        ApiKeyAuthenticationManager manager = new ApiKeyAuthenticationManager(propertiesWithOneKey());

        StepVerifier.create(manager.authenticate(new ApiKeyAuthenticationToken("valid-key-123")))
                .assertNext(auth -> {
                    assertThat(auth.isAuthenticated()).isTrue();
                    assertThat(auth.getName()).isEqualTo("merchant-app");
                    assertThat(((ApiKeyAuthenticationToken) auth).getMerchantId()).isEqualTo("merchant-42");
                    assertThat(auth.getAuthorities())
                            .extracting(GrantedAuthority::getAuthority)
                            .containsExactly("ROLE_MERCHANT");
                })
                .verifyComplete();
    }

    @Test
    void rejectsAnUnknownKey() {
        ApiKeyAuthenticationManager manager = new ApiKeyAuthenticationManager(propertiesWithOneKey());

        StepVerifier.create(manager.authenticate(new ApiKeyAuthenticationToken("not-a-real-key")))
                .expectError(org.springframework.security.authentication.BadCredentialsException.class)
                .verify();
    }
}
