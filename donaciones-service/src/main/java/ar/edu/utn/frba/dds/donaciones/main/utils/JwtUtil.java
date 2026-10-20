package ar.edu.utn.frba.dds.donaciones.main.utils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import org.springframework.beans.factory.annotation.Value;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Component;

@Component("donacionesJwtUtil")
public class JwtUtil {
  public static final String CLAIM_ROL = "rol";
  public static final String CLAIM_PERMISOS = "permisos";
  public static final String CLAIM_USUARIO_ID = "usuarioId";
  public static final String CLAIM_TYPE = "type";
  public static final String TYPE_REFRESH = "refresh";

  private final Key key;

  public JwtUtil(@Value("${jwt.secret}") String key) {
    this.key = Keys.hmacShaKeyFor(key.getBytes(StandardCharsets.UTF_8));
  }

  public Claims parsearClaims(String token){
    return Jwts.parserBuilder()
        .setSigningKey(key)
        .build()
        .parseClaimsJws(token)
        .getBody();
  }
}
