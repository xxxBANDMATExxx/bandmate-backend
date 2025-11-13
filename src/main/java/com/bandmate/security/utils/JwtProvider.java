package com.bandmate.security.utils;

import java.util.Date;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtProvider {

    private static final Logger log = LoggerFactory.getLogger(JwtProvider.class);
    

    @Value("${jwt.secret-key}")
    private String secretString;

    @Value("${jwt.expiration-ms}")
    private long tokenValidityInMilliseconds;

    private SecretKey key;

    /**
     * @PostConstruct : 빈(Bean)이 생성된 후 주입받은 secretString 값을 Base64 디코드하여 SecretKey 객체로 변환합니다.
     */
    @PostConstruct
    public void init() {
        byte[] keyBytes = Decoders.BASE64.decode(secretString);
        this.key = Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Access Token 생성
     *
     * @param username (사용자 ID 또는 이메일)
     * @param role (사용자 권한)
     * @return 생성된 JWT 문자열
     */
    public String createToken(String username, String role) {
        long now = System.currentTimeMillis();
        Date validity = new Date(now + this.tokenValidityInMilliseconds);

        return Jwts.builder()
                .subject(username) // 'sub' 클레임 (주제)
                .claim("role", role) // 'role' 커스텀 클레임
                .issuedAt(new Date(now)) // 'iat' 클레임 (발급 시간)
                .expiration(validity) // 'exp' 클레임 (만료 시간)
                .signWith(key) // 사용할 암호화 키와 알고리즘 (key 객체에 알고리즘 정보가 포함됨)
                .compact();
    }

    /**
     * 토큰에서 Claims(정보) 추출
     *
     * @param token (검증할 JWT)
     * @return 토큰에서 추출한 Claims
     */
    private Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(key) // 서명 검증에 사용할 키
                .build()
                .parseSignedClaims(token) // 파싱 및 검증
                .getPayload(); // Claims 반환
    }

    /**
     * 토큰에서 사용자 이름(subject) 추출
     *
     * @param token
     * @return 사용자 이름
     */
    public String getMemberEmailFromToken(String token) {
        return getClaims(token).getSubject();
    }

    /**
     * 토큰에서 권한 정보 추출
     *
     * @param token
     * @return 권한 (e.g., "ROLE_USER", "ROLE_ADMIN")
     */
    public String getRoleFromToken(String token) {
        return getClaims(token).get("role", String.class);
    }

    /**
     * 토큰 유효성 검증
     *
     * @param token
     * @return 유효하면 true, 아니면 false
     */
    public boolean validateToken(String token) {
        try {
            // jjwt 0.12.x 버전부터는 파서 빌더를 사용하여 Jws<Claims> 객체를 받지 않고
            // 예외 처리로 유효성을 검사하는 것이 표준입니다.
            Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (SignatureException e) {
            log.warn("Invalid JWT signature: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.warn("Invalid JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.warn("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.warn("JWT token is unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.warn("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }
    
    public Date getExpirationDate(String token) {
    	return Jwts.parser()
    			   .verifyWith(key)
    			   .build()
    			   .parseSignedClaims(token)
    			   .getPayload()
    			   .getExpiration();
    }
    
}
