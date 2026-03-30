// =====================================================================
// SecurityConfig.java - Spring Security Configuration
// =====================================================================
// Spring Security, by default, locks down EVERY endpoint and shows
// a login page. Since we are building our own login/register system,
// we need to DISABLE the default behavior and configure it ourselves.
//
// @Configuration → Tells Spring this class provides configuration beans
// @EnableWebSecurity → Enables Spring Security's web security support
// =====================================================================

package com.jobtrackr.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // ---------------------------------------------------------------
    // SecurityFilterChain Bean
    // ---------------------------------------------------------------
    // This bean defines our entire security policy in a fluent API.
    // We tell Spring: "Allow all requests to /api/** without any auth."
    // This makes our app work with our own login system via JavaScript.
    // ---------------------------------------------------------------
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF (Cross-Site Request Forgery) protection.
            // CSRF protection is meant for browser-based form submissions.
            // Since our frontend sends JSON requests from JavaScript (not HTML forms),
            // we disable it. (In a production app with sessions, you'd keep CSRF on.)
            .csrf(csrf -> csrf.disable())

            // Configure CORS using our corsConfigurationSource bean below
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // Configure which requests are allowed without authentication
            .authorizeHttpRequests(auth -> auth
                // Allow ALL requests to /api/** (our REST API) without login.
                // This means anyone can call our API endpoints.
                // We handle user identity ourselves via userId in requests.
                .requestMatchers("/api/**").permitAll()
                // Permit any other requests too (for now)
                .anyRequest().permitAll()
            )

            // Disable the default login page (we have our own HTML form)
            .formLogin(form -> form.disable())

            // Disable HTTP Basic Auth popup in the browser
            .httpBasic(basic -> basic.disable());

        return http.build();
    }

    // ---------------------------------------------------------------
    // PasswordEncoder Bean
    // ---------------------------------------------------------------
    // BCryptPasswordEncoder is the industry-standard way to hash passwords.
    // When we call passwordEncoder.encode("mypassword"), it produces
    // something like "$2a$10$N4hU...abc" which cannot be reversed.
    // This bean is @Autowired into UserService automatically.
    // ---------------------------------------------------------------
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ---------------------------------------------------------------
    // CORS Configuration Bean
    // ---------------------------------------------------------------
    // CORS = Cross-Origin Resource Sharing.
    // By default, browsers BLOCK requests from one origin (e.g., a file
    // opened from Desktop) to another origin (e.g., localhost:8080).
    // This configuration tells Spring to ALLOW such cross-origin requests.
    // ---------------------------------------------------------------
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*")); // Allow ALL origins
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
