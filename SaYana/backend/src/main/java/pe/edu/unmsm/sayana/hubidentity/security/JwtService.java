package pe.edu.unmsm.sayana.hubidentity.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pe.edu.unmsm.sayana.hubidentity.domain.Rol;
import pe.edu.unmsm.sayana.hubidentity.domain.Usuario;

@Service
public class JwtService {

    private final SecretKey clave;
    private final long expiracionMinutos;

    public JwtService(@Value("${sayana.jwt.secret}") String secreto,
                      @Value("${sayana.jwt.expiracion-minutos}") long expiracionMinutos) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.expiracionMinutos = expiracionMinutos;
    }

    public String generarToken(Usuario usuario, String jti) {
        Instant ahora = Instant.now();
        Instant expira = ahora.plusSeconds(expiracionMinutos * 60);
        var builder = Jwts.builder()
                .subject(String.valueOf(usuario.getId()))
                .id(jti)
                .claim("correo", usuario.getCorreo())
                .claim("roles", usuario.getRoles().stream().map(Rol::getCodigo).toList())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(expira));
        if (usuario.getPerfilInstitucional() != null) {
            builder.claim("perfil", usuario.getPerfilInstitucional().name());
        }
        return builder.signWith(clave).compact();
    }

    public Claims parsear(String token) {
        return Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
    }

    public LocalDateTime fechaExpiracion() {
        return LocalDateTime.now().plusMinutes(expiracionMinutos);
    }
}
