package ru.gorshkov.bank_rest.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import ru.gorshkov.bank_rest.dto.UserJwtDto;
import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private Long expiration;

    public String generateToken(UserJwtDto userJwtDto) {
        Map<String, Object> claims = new HashMap<>();

        List<String> roles = userJwtDto.roles().stream()
                .map(Enum::name)
                .toList();
        claims.put("roles", roles);
        claims.put("userId", userJwtDto.id());


        return Jwts.builder()
                .subject(userJwtDto.login())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .claims(claims)
                .signWith(getSignedKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    private Key getSignedKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes());
    }

    public Claims verifySignatureAndExtractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith((SecretKey) getSignedKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Date getExpiration(String token) {
        return verifySignatureAndExtractAllClaims(token).getExpiration();
    }

    public boolean isTokenExpired(String token) {
        return getExpiration(token).before(new Date());
    }

    public List<SimpleGrantedAuthority> getAuthorities(String token) {
        List<String> rolesString = verifySignatureAndExtractAllClaims(token).get("roles", List.class);

        return rolesString.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .toList();
    }

    public Long getUserId(String token) {
        return  verifySignatureAndExtractAllClaims(token).get("userId", Long.class);
    }

    public String getUserName(String token) {
        return  verifySignatureAndExtractAllClaims(token).getSubject();
    }
}