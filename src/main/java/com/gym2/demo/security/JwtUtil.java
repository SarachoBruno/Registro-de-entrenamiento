package com.gym2.demo.security;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;


@Component
public class JwtUtil {
    @Value("${jwt.secret.key}")
    private String secret;
    @Value("${jwt.time.expiration}")
    private long expirationMillis;
    @Value("${jwt.issuer:miapp}") // si querés poner un valor por defecto
    private String issuer;

    //Este metodo sera utlizado en la generacion del token; devuelve un objeto del tipo key
    private Key getSigningKey() {
        byte[] keyBytes; //Declara un arreglo de bytes que representará la clave secreta en formato binario
        try {
            keyBytes = Decoders.BASE64.decode(secret); //Primero intenta decodificar el secret asumiendo que está en Base64
        } catch (Exception e) { 
            keyBytes = secret.getBytes(); //Si falla la decodificación (porque el secret no está en Base64, sino en texto plano), entonces usa directamente los bytes de la cadena secret.getBytes()
        }
        return Keys.hmacShaKeyFor(keyBytes); //Convierte los bytes en una clave segura de tipo Key
    }

    public String generateToken(String username, List<String> roles){
        Instant now = Instant.now(); //Obtiene la fecha y hora actuales (en UTC) como un objeto Instant, esto se usa para definir el momento en el que se creó el token (issuedAt) y para calcular la expiración (expiration).
        return Jwts.builder() //Inicia la construcción del token JWT
            .setSubject(username) //Define el subject del token, que normalmente es el usuario autenticado
            .setIssuedAt(Date.from(now))  //Define la fecha y hora exacta en la que el token fue emitido.
            .setExpiration(Date.from(now.plusMillis(expirationMillis))) //Define la fecha de expiración del token.
            .setIssuer(issuer) //Define quién emitió el token (el issuer)
            .addClaims(Map.of("roles", roles)) //Agrega un claim personalizado al token: "roles".Esto guarda una lista con los roles del usuario (["USER", "ADMIN"]).Permite que el cliente y el servidor sepan qué permisos tiene ese usuario sin consultar la base de datos cada vez.
            .signWith(getSigningKey(), SignatureAlgorithm.HS256) //Firma el token digitalmente usando tu clave secreta (getSigningKey()) y el algoritmo HS256 (HMAC-SHA256).Esto garantiza que el token no pueda ser manipulado. Si alguien lo cambia, la firma no coincide y se invalida.
            .compact(); //Finaliza la construcción y devuelve el JWT como un String en formato compacto
    }

    public boolean isTokenValid(String token){
        try{
            Date exp = extractClaim(token, Claims::getExpiration);
            return exp.after(new Date());
        }
        catch(Exception e){
            return false;
        }
    }

    public String extractUsername(String token){
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> resolver){
        final Claims claims = extractAllClaims(token);
        return resolver.apply(claims);
    }
    
    private Claims extractAllClaims(String token){
        return Jwts.parserBuilder()
            .setSigningKey(getSigningKey())
            .build()
            .parseClaimsJws(token)
            .getBody();
    }

    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String token){
        Claims claims = extractAllClaims(token); //Parsea el JWT y obtenés los claims
        Object raw = claims.get("roles"); // Busca la clave "roles" en el payload
        if (raw instanceof List) {
            return (List<String>) raw;
        }
        return List.of();
    }

} 
