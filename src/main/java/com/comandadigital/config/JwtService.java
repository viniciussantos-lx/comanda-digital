package com.comandadigital.config;
import com.comandadigital.entity.Usuario;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Function;
@Slf4j @Service
public class JwtService {
    @Value("${jwt.secret}") private String secret;
    @Value("${jwt.expiration}") private long expiration;
    public String gerarToken(Usuario usuario) {
        Map<String,Object> claims = new HashMap<>();
        claims.put("id", usuario.getId());
        claims.put("nome", usuario.getNome());
        claims.put("role", usuario.getPerfil().name());
        return Jwts.builder().claims(claims).subject(usuario.getEmail())
            .issuedAt(new Date(System.currentTimeMillis()))
            .expiration(new Date(System.currentTimeMillis()+expiration))
            .signWith(getSigningKey()).compact();
    }
    public boolean isTokenValido(String token, UserDetails u) {
        try { return extrairEmail(token).equals(u.getUsername()) && !isTokenExpirado(token); }
        catch (JwtException|IllegalArgumentException e) { log.warn("[JWT] Token inválido: {}", e.getMessage()); return false; }
    }
    public String extrairEmail(String token) { return extrairClaim(token, Claims::getSubject); }
    public <T> T extrairClaim(String token, Function<Claims,T> resolver) { return resolver.apply(extrairTodosClaims(token)); }
    private boolean isTokenExpirado(String token) { return extrairClaim(token, Claims::getExpiration).before(new Date()); }
    private Claims extrairTodosClaims(String token) { return Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token).getPayload(); }
    private SecretKey getSigningKey() { return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); }
}
