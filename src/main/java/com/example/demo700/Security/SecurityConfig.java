package com.example.demo700.Security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.SecurityProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.multipart.support.MultipartFilter;

@Configuration
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    @Autowired
    private RateLimitingFilter rateLimitingFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                // 🔴 CSRF off (API based app)
                .csrf(csrf -> csrf.disable())

                // 🔴 Enable CORS
                .cors(cors -> {
                })

                // 🔴 Stateless session (JWT)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 🔴 Authorization rules
                .authorizeHttpRequests(auth -> auth
                        // ✅ VERY IMPORTANT for Flutter Web
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // ✅ NEW: WebSocket handshake must be unauthenticated.
                        //
                        //    Why: SockJS initiates the connection with a plain
                        //    HTTP GET /ws/info (and /ws/{server}/{session}/websocket).
                        //    The browser cannot attach an Authorization header to
                        //    that request — that's a browser security rule, not a
                        //    Spring one.
                        //
                        //    Auth still happens — it just moves from the HTTP
                        //    handshake to the STOMP CONNECT frame, where the
                        //    client sends `Authorization: Bearer <jwt>` via
                        //    stompConnectHeaders. The interceptor in
                        //    WebSocketConfig.configureClientInboundChannel reads
                        //    it and sets accessor.setUser(...).
                        .requestMatchers("/ws", "/ws/**", "/websocket", "/websocket/**").permitAll()

                        // ✅ Public APIs
                        .requestMatchers("/api/auth/register", "/api/auth/login",
                                         "/api/auth/login/phone", "/api/auth/login/email", "/api/auth/2fa/verify").permitAll()
                        .requestMatchers(HttpMethod.GET, "/**").permitAll()

                        // 🔐 Everything else needs JWT
                        .anyRequest().authenticated())

                // 🔴 Add JWT filter
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(rateLimitingFilter, JwtFilter.class);

        return http.build();
    }

    @Bean
    public FilterRegistrationBean<MultipartFilter> multipartFilter() {
        FilterRegistrationBean<MultipartFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new MultipartFilter());
        return registrationBean;
    }
}
