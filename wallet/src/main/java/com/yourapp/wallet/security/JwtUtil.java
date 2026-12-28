package com.yourapp.wallet.security;

import io.jsonwebtoken.*;

import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {
    //Secret ตัวเอง
    @Value("${jwt.secret}")
    private  String secret;
    private final long EXPIRE_MS = 86400000; //1day


    private Key getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }


    // สร้าง Token
    public String generateToken(String username){
        return Jwts.builder()
            .setSubject(username)
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + EXPIRE_MS))
            .signWith(getKey())
            .compact();
    
    }


    // ดึง username จาก Token
    public String extractUsername(String token){
        return Jwts.parserBuilder()
            .setSigningKey(getKey())
            .build()
            .parseClaimsJws(token)
            .getBody()
            .getSubject();
    }

    // ดึงข้อมูลวันหมดอายุออกจาก Token
    public Date extractExpiration(String token){
        return Jwts.parserBuilder().setSigningKey(getKey()).build().parseClaimsJws(token).getBody().getExpiration();
    }

    // เช็คว่า Token หมดอายุหรือยัง
    private boolean isTokenExpired(String token){
        return extractExpiration(token).before(new Date());
    
    }

    // ตรวจ Token ใช้ได้หรือไม่
    public boolean isTokenValid(String token, UserDetails userDetails){
        try {
            final String username = extractUsername(token);
            
            //เช็คว่า username ตรงกันและ Token ยังไม่หมดอายุ 
            return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));

        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }



}
