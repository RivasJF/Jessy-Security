package dev.rivasjf.jessysecurity.auth.services;

import dev.rivasjf.jessysecurity.user.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    @Value("${JWT_SECRET_KEY}")
    private String secretKey;
    @Value("${JWT_EXPIRATION}")
    private Long expiration;
    @Value("${JWT_REFRESH_EXPIRATION}")
    private Long refreshExpiration;


    public String generateToken(User user){
        return this.buildToken(user, expiration);
    }

    public String refreshToken(User user){
        return this.buildToken(user, refreshExpiration);
    }

    private String buildToken(User user, Long expiration){
        return Jwts.builder()
                .id(user.getId().toString())
                .subject(user.getEmail())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(this.getSingSecretKey())
                .compact();
    }

    public String extractUsername(String token){
        try {
            Claims jwtToken = Jwts.parser()
                    .verifyWith(this.getSingSecretKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return jwtToken.getSubject();
        } catch (io.jsonwebtoken.JwtException e) {
            return null;
        }
    }

    public String extractId(String token) {
        try {
            Claims jwtToken = Jwts.parser()
                    .verifyWith(this.getSingSecretKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return jwtToken.getId();
        } catch (io.jsonwebtoken.JwtException e) {
            return null;
        }
    }

    public boolean isTokenValid(String token, User user){
        String username = this.extractUsername(token);
        if (username == null) return false;
        return (username.equals(user.getEmail())) && !this.isTokenExpired(token);
    }
    public boolean isTokenValid(String token, UserDetails user){
        String username = this.extractUsername(token);
        if (username == null) return false;
        return (username.equals(user.getUsername())) && !this.isTokenExpired(token);
    }

    private boolean isTokenExpired(String token){
        try {
            Claims jwtToken = Jwts.parser()
                    .verifyWith(this.getSingSecretKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return jwtToken.getExpiration().before(new Date());
        } catch (io.jsonwebtoken.JwtException e) {
            return true;
        }
    }

    private SecretKey getSingSecretKey(){
        byte[] keyBytes = secretKey.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
