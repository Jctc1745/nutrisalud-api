package com.nutrisalud.api.service;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.nutrisalud.api.entity.Usuario;
import com.nutrisalud.api.enums.Rol;

class TokenServiceTest {

    @Test
    void generaTokenConUsuarioYRolEnLosClaims() {
        // Arrange
        SecretKey clave = new SecretKeySpec(
                "clave-de-prueba-con-mas-de-32-caracteres-xx".getBytes(StandardCharsets.UTF_8),
                "HmacSHA256");
        JwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(clave));
        JwtDecoder decoder = NimbusJwtDecoder.withSecretKey(clave)
                .macAlgorithm(MacAlgorithm.HS256).build();
        TokenService service = new TokenService(encoder, 60);

        Usuario u = new Usuario();
        u.setUsername("medico");
        u.setRol(Rol.MEDICO);

        // Act
        Jwt jwt = decoder.decode(service.generar(u));

        // Assert
        assertEquals("medico", jwt.getSubject());
        assertEquals("MEDICO", jwt.getClaimAsString("rol"));
        assertTrue(jwt.getExpiresAt().isAfter(Instant.now()));
    }
}