package com.neel.taskapi.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

  private static final String SECRET =
    "taskapi-super-secret-key-must-be-32-chars!!";
  private static final long EXPIRATION = 1000 * 60 * 60 * 24; // 24 hours

  private SecretKey getKey() {
    return Keys.hmacShaKeyFor(SECRET.getBytes());
  }

  public String generateToken(String username) {
    return Jwts
      .builder()
      .subject(username)
      .issuedAt(new Date())
      .expiration(new Date(System.currentTimeMillis() + EXPIRATION))
      .signWith(getKey())
      .compact();
  }

  public String extractUsername(String token) {
    return Jwts
      .parser()
      .verifyWith(getKey())
      .build()
      .parseSignedClaims(token)
      .getPayload()
      .getSubject();
  }

  public boolean isTokenValid(String token) {
    try {
      extractUsername(token);
      return true;
    } catch (JwtException e) {
      return false;
    }
  }
}
