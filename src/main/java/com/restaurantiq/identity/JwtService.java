package com.restaurantiq.identity;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

@Service
public class JwtService {
    private final SecretKey key; private final long expirationMinutes;
    public JwtService(@Value("${app.jwt.secret}") String secret,@Value("${app.jwt.expiration-minutes}") long expirationMinutes) {
        if(secret.getBytes(StandardCharsets.UTF_8).length<32) throw new IllegalStateException("JWT_SECRET must contain at least 32 bytes");
        key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); this.expirationMinutes=expirationMinutes;
    }
    public String issue(AppUser user) {
        return issue(user, user.getRole().name());
    }
    public String issueDemo(AppUser user) {
        return issue(user, "DEMO");
    }
    private String issue(AppUser user, String role) {
        Instant now=Instant.now();
        return Jwts.builder().subject(user.getId().toString()).claim("org",user.getOrganization().getId().toString()).claim("branch",user.getBranch().getId().toString()).claim("email",user.getEmail()).claim("role",role).issuedAt(Date.from(now)).expiration(Date.from(now.plusSeconds(role.equals("DEMO") ? 1800 : expirationMinutes*60))).signWith(key).compact();
    }
    public Claims parse(String token) { return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload(); }
    public long getExpirationSeconds(){return expirationMinutes*60;}
}
