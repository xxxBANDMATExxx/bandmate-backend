package com.bandmate.security.utils;

import java.security.SecureRandom;
import java.util.Base64;

public class SecurityKeygen {
	
	/*
	public static void main(String[] args) {
		// HS512 (512비트 = 64바이트) - 권장
        String hs512Key = generateSecretKey(64);
        System.out.println("--- HS512 (64 Bytes) - Recommended ---");
        System.out.println(hs512Key);
        System.out.println();
	}
	*/
	
	/**
     * 지정된 바이트 크기(HS512의 경우 64바이트)를 기반으로
     * 암호학적으로 안전한 Base64 인코딩 시크릿 키를 생성합니다.
     *
     * @param bytes (권장: 32(HS256), 48(HS384), 64(HS512))
     * @return Base64 인코딩된 시크릿 키 문자열
     */
    public static String generateSecretKey(int bytes) {
        if (bytes < 32) {
            // HMAC-SHA-256 (HS256)의 최소 키 길이는 256비트(32바이트)입니다.
            throw new IllegalArgumentException("Key size must be at least 32 bytes for HS256.");
        }
        
        // 1. 암호학적으로 안전한 난수 생성기
        SecureRandom secureRandom = new SecureRandom();
        
        // 2. 지정된 크기의 바이트 배열 생성
        byte[] keyBytes = new byte[bytes];
        
        // 3. 바이트 배열을 난수로 채움
        secureRandom.nextBytes(keyBytes);
        
        // 4. Base64 인코더를 사용하여 문자열로 변환
        String base64Key = Base64.getEncoder().encodeToString(keyBytes);
        
        return base64Key;
    }
}
