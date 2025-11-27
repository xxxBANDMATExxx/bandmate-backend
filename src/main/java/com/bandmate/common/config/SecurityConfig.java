package com.bandmate.common.config;

import java.util.Arrays;

import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.bandmate.security.filter.JwtAuthenticationFilter;
import com.bandmate.security.handler.jwt.JwtAccessDeniedHandler;
import com.bandmate.security.handler.jwt.JwtAuthenticationEntryPoint;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
	
	private static String[] PERMIT_REQUSET_URI = {
			 "/api/auth/join"
			,"/api/login"
			,"/api/auth/login"
			,"/api/reissue"
			,"/mapper/**"
			,"/api/band/**"
			,"/api/performance/**"
			,"/performance/**"
			,"/api/studio/**"
			,"/api/guest/**"
			,"/api/auth/password-reset-request"
			,"/api/auth/reset-password"
			,"/api/trade/**"
			,"/attachment/**"
			,"/band/**"
	};
	
	private final JwtAuthenticationFilter jwtAuthenticationFilter; 
	private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
	private final JwtAccessDeniedHandler jwtAccessDeniedHandler;
	
	/*
    private final AuthController authController;

    SecurityConfig(AuthController authController) {
        this.authController = authController;
    }
	*/
    
	@Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())  // REST API는 CSRF 비활성화
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))  // CORS 설정
            .authorizeHttpRequests(auth -> auth
            	.requestMatchers(PERMIT_REQUSET_URI).permitAll()
            	.requestMatchers(HttpMethod.GET, "/band/**", "/api/band/**").permitAll()
            	.requestMatchers("/api/auth/logout").authenticated()
                .anyRequest().authenticated()  // 허용된 주소외에는 인증설정	
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            .exceptionHandling(error -> error
            							.authenticationEntryPoint(jwtAuthenticationEntryPoint) // 401에러처리
            						    .accessDeniedHandler(jwtAccessDeniedHandler) //403에러처리
            );
        
        return http.build();
    }

	@Bean
	AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
	        throws Exception {
	    return authenticationConfiguration.getAuthenticationManager();
	}
	
    @Bean
    PasswordEncoder passwordEncoder(){
    	// DelegatingPasswordEncoder를 생성하여 반환합니다.
        // 이 인코더는 기본적으로 {bcrypt}, {noop}, {pbkdf2}, {scrypt} 등 
        // 다양한 프리픽스를 지원합니다.
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    // CORS 설정 (React 연동 대비)
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000", "http://localhost:5173", "http://bandmate.store", "https://bandmate.store"));  // React 개발 서버
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
    
    /**
     * 정적 리소스(static resources) 제외 설정
     * 설정된 경로는 Security Filter Chain을 아예 타지 않습니다.
     */
    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring()
                .requestMatchers(PathRequest.toStaticResources().atCommonLocations()) // 정적 리소스 기본 위치 (css, js, images 등)
                .requestMatchers("/favicon.*", "/resources/**", "/error", "/attachment/**");
    }
}