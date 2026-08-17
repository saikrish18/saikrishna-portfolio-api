package dev.saikrishna.portfolio.api.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

/**
 * Signs short-lived tokens that let the public API reveal exactly one non-published project —
 * used by the admin "Preview" button so a draft can be viewed through the real public
 * components before it's published, without requiring a login on the public site.
 * Deliberately separate from JwtService: these tokens carry no role claim and are never
 * accepted as an Authorization bearer token, so they can't be used to gain admin access.
 */
@Service
public class PreviewTokenService {

    private static final String ENTITY_TYPE_PROJECT = "PROJECT";
    private static final long TTL_MINUTES = 30;

    private final SecretKey signingKey;

    public PreviewTokenService(JwtProperties properties) {
        this.signingKey = Keys.hmacShaKeyFor(properties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String issueForProject(UUID projectId) {
        Instant now = Instant.now();
        return Jwts.builder()
            .subject("preview")
            .claim("entityType", ENTITY_TYPE_PROJECT)
            .claim("entityId", projectId.toString())
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plus(TTL_MINUTES, ChronoUnit.MINUTES)))
            .signWith(signingKey)
            .compact();
    }

    public Instant expirationOf(String token) {
        return Jwts.parser().verifyWith(signingKey).build()
            .parseSignedClaims(token).getPayload().getExpiration().toInstant();
    }

    /** Returns the previewed project id if the token is valid and scoped to a project, else null. */
    public UUID resolveProjectId(String token) {
        try {
            var claims = Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
            if (!ENTITY_TYPE_PROJECT.equals(claims.get("entityType", String.class))) {
                return null;
            }
            return UUID.fromString(claims.get("entityId", String.class));
        } catch (Exception e) {
            return null;
        }
    }
}
