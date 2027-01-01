package com.hua.greenride.web.security;

import com.hua.greenride.core.port.model.UserView;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class JwtTokenService {
    private final JwtEncoder jwtEncoder;
    private final Duration expiration;

    public JwtTokenService(JwtEncoder jwtEncoder, @Value("${jwt.expiration}") Duration expiration){
        if(jwtEncoder == null){
            throw new NullPointerException();
        }

        if(expiration == null){
            throw new NullPointerException();
        }

        this.jwtEncoder = jwtEncoder;
        this.expiration = expiration;
    }

    public String createToken(UserView userView){
        if(userView == null){
            throw new NullPointerException();
        }

        Instant now = Instant.now();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(userView.id().toString())
                .claim("role", userView.role().name())
                .issuedAt(now)
                .expiresAt(now.plus(expiration))
                .build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public long getExpirationSeconds(){
        return expiration.toSeconds();
    }
}
