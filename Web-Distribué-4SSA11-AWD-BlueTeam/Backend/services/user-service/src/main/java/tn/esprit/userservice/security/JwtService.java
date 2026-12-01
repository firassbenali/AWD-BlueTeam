package tn.esprit.userservice.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tn.esprit.userservice.entity.User;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

/**
 * Génère les tokens JWT après un login réussi.
 * Token = header.payload.signature (HMAC-SHA512 avec une clé secrète partagée avec la Gateway).
 * La Gateway vérifie la signature : si quelqu'un modifie le payload (ex. role CLIENT -> ADMIN),
 * la signature ne correspond plus et la requête est refusée (401).
 */
@Service
public class JwtService {

    private final SecretKey key;
    private final long expirationMinutes;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration-minutes:60}") long expirationMinutes) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.expirationMinutes = expirationMinutes;
    }

    public String generateToken(User user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(user.getEmail())                       // "sub" : qui est l'utilisateur
                .claim("userId", user.getId())
                .claim("role", user.getRole().name())           // utilisé par la Gateway pour les droits
                .issuer("user-service")
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(expirationMinutes, ChronoUnit.MINUTES)))
                .signWith(key)
                .compact();
    }

    public long getExpirationSeconds() {
        return expirationMinutes * 60;
    }
}
