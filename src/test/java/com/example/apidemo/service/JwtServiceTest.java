package com.example.apidemo.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {
    private String issue(JwtService issuer) {
        ReflectionTestUtils.setField(issuer, "jwtExpirationMs", 60000L);
        return issuer.generateAccessToken(User.withUsername("student")
                .password("unused").roles("USER").build());
    }

    @Test
    void defaultKeyIsStableWithinAnInstanceAndChangesOnRestart() {
        JwtService issuer = new JwtService("");
        String token = issue(issuer);
        assertEquals("student", issuer.extractUsername(token));
        assertThrows(SignatureException.class, () -> new JwtService("").extractUsername(token));
    }

    @Test
    void explicitlyConfiguredKeyWorksAcrossInstances() {
        String key = Base64.getEncoder().encodeToString(Jwts.SIG.HS256.key().build().getEncoded());
        String token = issue(new JwtService(key));
        assertEquals("student", new JwtService(key).extractUsername(token));
    }
}
