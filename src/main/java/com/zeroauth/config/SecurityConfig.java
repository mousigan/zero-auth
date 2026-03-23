package com.zeroauth.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zeroauth.filter.ContinuousAuthenticationFilter;
import com.zeroauth.filter.JwtAuthenticationFilter;
import com.zeroauth.filter.MtlsPreAuthFilter;
import com.zeroauth.security.JwtService;
import com.zeroauth.service.*;
import com.zeroauth.ztna.PolicyDecisionPoint;
import com.zeroauth.ztna.SessionWindowEvaluator;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    
    @Lazy
    @Autowired
    private MtlsPreAuthFilter mtlsFilter;
    
    @Autowired
    private JwtAuthenticationFilter jwtFilter;
    
    @Autowired
    private ContinuousAuthenticationFilter continuousFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/**", "/actuator/health").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .addFilterBefore(mtlsFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
            
        return http.build();
    }

    @Bean
    public FilterRegistrationBean<ContinuousAuthenticationFilter> continuousAuthFilter(
            JwtService jwtService, BehaviorEmbeddingService behaviorEmbeddingService,
            BehaviorProfileService behaviorProfileService, com.zeroauth.risk.RiskEngineService riskEngineService,
            DevicePostureService devicePostureService, NetworkContextService networkContextService,
            TemporalPatternService temporalPatternService, IsolationForestClient isolationForestClient,
            PolicyDecisionPoint pdp, SessionWindowEvaluator sessionEvaluator,
            ObjectMapper objectMapper, RedisTemplate<String, String> redisTemplate) {
        
        FilterRegistrationBean<ContinuousAuthenticationFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new ContinuousAuthenticationFilter(
            jwtService, behaviorEmbeddingService, behaviorProfileService, riskEngineService,
            devicePostureService, networkContextService, temporalPatternService, isolationForestClient,
            pdp, sessionEvaluator, objectMapper, redisTemplate));
        
        registrationBean.addUrlPatterns("/api/*");
        registrationBean.setOrder(3); // After mTLS (1) and JWT (2)
        return registrationBean;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:3000", "https://localhost"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
