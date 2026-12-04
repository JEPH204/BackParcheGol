package com.parcheGol.parcheGolBack.service;

import com.parcheGol.parcheGolBack.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class TokenService {

    // Genera el JWT firmado con la llave HMAC configurada en jwt.secreto.
    private final JwtEncoder jwtEncoder;
    private final long minutos;

    public TokenService(JwtEncoder jwtEncoder, @Value("${jwt.minutos}") long minutos) {
        this.jwtEncoder = jwtEncoder;
        this.minutos = minutos;
    }

    public String generar(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .subject(usuario.getCorreo())
                .claim("rol", usuario.getRol().name())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(minutos, ChronoUnit.MINUTES))
                .build();

        return jwtEncoder.encode(JwtEncoderParameters.from(datos)).getTokenValue();
    }
}
