package duoc.huertohogar.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

/**
 * Genera y valida los tokens JWT (firmados con HMAC-SHA256).
 * El token lleva como "subject" el email del usuario y sus roles en el claim "roles".
 */
@Service
public class JwtService {

    private final SecretKey clave;
    private final long expiracionMs;

    public JwtService(@Value("${huertohogar.jwt.secret}") String secretoBase64,
                      @Value("${huertohogar.jwt.expiracion-ms}") long expiracionMs) {
        this.clave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretoBase64));
        this.expiracionMs = expiracionMs;
    }

    /** Crea un token firmado para el usuario autenticado. */
    public String generarToken(UserDetails usuario) {
        Date ahora = new Date();
        List<String> roles = usuario.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return Jwts.builder()
                .subject(usuario.getUsername())
                .claim("roles", roles)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + expiracionMs))
                .signWith(clave)
                .compact();
    }

    /** Devuelve el email (subject) del token. Lanza JwtException si el token no es válido o expiró. */
    public String extraerUsername(String token) {
        return extraerClaims(token).getSubject();
    }

    /** Un token es válido si la firma es correcta, no ha expirado y pertenece al usuario indicado. */
    public boolean esTokenValido(String token, UserDetails usuario) {
        try {
            Claims claims = extraerClaims(token);
            return usuario.getUsername().equalsIgnoreCase(claims.getSubject())
                    && claims.getExpiration().after(new Date());
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    public long getExpiracionMs() {
        return expiracionMs;
    }

    private Claims extraerClaims(String token) {
        // parseSignedClaims valida la firma y la expiración (lanza ExpiredJwtException si expiró).
        return Jwts.parser()
                .verifyWith(clave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
