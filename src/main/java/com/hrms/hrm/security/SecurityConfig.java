package com.hrms.hrm.security;

import com.hrms.hrm.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
<<<<<<< HEAD
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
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

@RequiredArgsConstructor
@EnableWebSecurity
@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(
                "http://localhost:3000",
                "http://localhost:3001",
                "http://localhost:5173",
<<<<<<< HEAD
                "https://d3r66mj273315g.cloudfront.net",
                "https://d26mxacz2d6zh9.cloudfront.net"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Authorization", "Content-Disposition", "Content-Length", "Content-Type"));
=======
                "http://localhost:4200",
                "https://d1ujpx8cjlbvx.cloudfront.net"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Authorization"));
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.disable()))
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/error").permitAll()

                        // WebSocket
                        .requestMatchers("/ws/**").permitAll()

                        // Auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
<<<<<<< HEAD
                        .requestMatchers("/avatars/**").permitAll()
                        .requestMatchers("/api/documents/verify/**").permitAll()

                        .requestMatchers(HttpMethod.POST, "/api/users/save-fcm-token").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/users/remove-fcm-token").authenticated()
=======

>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                        .requestMatchers(HttpMethod.POST, "/auth/signup").hasRole("ADMIN")
                        .requestMatchers("/api/users/admin/**")
                        .hasRole("ADMIN")

                        .requestMatchers("/auth/**").permitAll()
<<<<<<< HEAD
                        // attachments served via the open file controller (used by task module)
                        .requestMatchers("/api/files/**").permitAll()
                        // file‑download helper endpoints return CloudFront/S3 URLs; these should not block anonymous
                        .requestMatchers(HttpMethod.GET, "/api/documents/*/download").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/payroll/payslip/*/download").permitAll()
                        // if you eventually add EOD-specific download route(s) make them public here as well
                        
=======
                        .requestMatchers("/api/files/**").permitAll()
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                        .requestMatchers(HttpMethod.POST, "/auth/reset-password").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/auth/forgot-password").hasRole("ADMIN")

                        // ---------------- EMPLOYEE ----------------
                        .requestMatchers(HttpMethod.GET, "/api/employees/get-all-employees")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "TEAM_LEADER")

                        .requestMatchers(HttpMethod.GET, "/api/employees/{idt}")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "EMPLOYEE", "TEAM_LEADER")

                        .requestMatchers(HttpMethod.GET, "/api/employees/department/**")
                        .hasAnyRole("HR", "ADMIN")

                        .requestMatchers(HttpMethod.POST, "/api/employees/*/avatar").authenticated()
                        .requestMatchers("/uploads/**").permitAll()

                        // ---------------- ATTENDANCE ----------------
<<<<<<< HEAD
                        .requestMatchers(HttpMethod.GET,"/api/attendance/today/all")
                        .hasAnyRole("EMPLOYEE", "TEAM_LEADER")

                        .requestMatchers(HttpMethod.PUT,"/api/attendance/update")
                        .hasAnyRole("ADMIN","HR")

                        .requestMatchers("/api/attendance/**")
                        .hasAnyRole("ADMIN", "HR", "EMPLOYEE", "MANAGER", "TEAM_LEADER")


                        // ---------------- TASKS ----------------
                        .requestMatchers( "/api/chat/**")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "TEAM_LEADER", "EMPLOYEE")

                        .requestMatchers(HttpMethod.POST, "/api/tasks/comments/**")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "TEAM_LEADER", "EMPLOYEE")

                        .requestMatchers(HttpMethod.POST, "/api/tasks/*/comments")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "TEAM_LEADER", "EMPLOYEE")

                        .requestMatchers(HttpMethod.PUT, "/api/tasks/comments/**")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "TEAM_LEADER", "EMPLOYEE")

                        .requestMatchers(HttpMethod.DELETE, "/api/tasks/comments/**")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "TEAM_LEADER", "EMPLOYEE")

                        .requestMatchers(HttpMethod.GET, "/api/tasks/*/comments")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "EMPLOYEE", "TEAM_LEADER")

                        .requestMatchers(HttpMethod.POST, "/api/tasks/*/status")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "EMPLOYEE", "TEAM_LEADER")

                        .requestMatchers(HttpMethod.POST, "/api/tasks/**")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "TEAM_LEADER")


                        .requestMatchers(HttpMethod.PUT, "/api/tasks/**")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "TEAM_LEADER")

=======
                        .requestMatchers("/api/attendance/**")
                        .hasAnyRole("ADMIN", "HR", "EMPLOYEE", "MANAGER", "TEAM_LEADER")

                        // ---------------- TASKS ----------------
                        .requestMatchers(HttpMethod.POST, "/api/tasks/**")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "TEAM_LEADER")

                        .requestMatchers(HttpMethod.PUT, "/api/tasks/**")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "TEAM_LEADER")

                        .requestMatchers(HttpMethod.PATCH, "/api/tasks/*/status")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "EMPLOYEE", "TEAM_LEADER")
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

                        .requestMatchers(HttpMethod.DELETE, "/api/tasks/**")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "TEAM_LEADER")

                        .requestMatchers(HttpMethod.GET, "/api/tasks/employee/**")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "EMPLOYEE", "TEAM_LEADER")

                        .requestMatchers(HttpMethod.GET, "/api/tasks")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "TEAM_LEADER")

                        // ---------------- LEAVES ----------------
<<<<<<< HEAD
                        .requestMatchers(
                                "/api/leaves/approve/**",
                                "/api/leaves/reject/**"
                        ).permitAll()

                        .requestMatchers(HttpMethod.POST, "/api/leaves")
                        .hasAnyRole("EMPLOYEE", "TEAM_LEADER", "HR")

                        .requestMatchers(HttpMethod.POST, "/api/leaves/apply-by-hr")
                        .hasAnyRole("ADMIN", "HR")

                        .requestMatchers(HttpMethod.POST, "/api/leaves/*/action")
                        .hasAnyRole("ADMIN", "HR", "MANAGER")

                        .requestMatchers(HttpMethod.PUT, "/api/leaves/*")
                        .hasAnyRole("ADMIN", "HR", "EMPLOYEE", "TEAM_LEADER")
=======
                        .requestMatchers(HttpMethod.POST, "/api/leaves")
                        .hasAnyRole("EMPLOYEE", "TEAM_LEADER")

                        .requestMatchers(HttpMethod.POST, "/api/leaves/*/action")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "TEAM_LEADER")
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

                        .requestMatchers(HttpMethod.GET, "/api/leaves/employee/**")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "EMPLOYEE", "TEAM_LEADER")

                        .requestMatchers(HttpMethod.GET, "/api/leaves/pending")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "TEAM_LEADER")

                        .requestMatchers(HttpMethod.GET, "/api/leaves")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "TEAM_LEADER")
<<<<<<< HEAD
                        .requestMatchers(HttpMethod.DELETE, "/api/leaves/**")
                        .hasAnyRole("ADMIN", "HR")

                        // ---------------- NOTIFICATIONS ----------------
                        .requestMatchers(HttpMethod.POST, "/api/notifications/**")
                        .hasAnyRole("ADMIN", "HR", "MANAGER", "TEAM_LEADER")

                        .requestMatchers(HttpMethod.DELETE, "/api/notifications/**")
                        .hasAnyRole("ADMIN", "EMPLOYEE", "HR", "TEAM_LEADER", "MANAGER")

                        .requestMatchers(HttpMethod.PATCH, "/api/notifications/**")
                        .authenticated()
=======

                        // ---------------- NOTIFICATIONS ----------------
                        .requestMatchers(HttpMethod.POST, "/api/notifications/**")
                        .hasRole("HR")

                        .requestMatchers(HttpMethod.DELETE, "/api/notifications/**")
                        .hasAnyRole("ADMIN", "EMPLOYEE", "HR", "TEAM_LEADER")

                        .requestMatchers(HttpMethod.PATCH, "/api/notifications/**")
                        .hasAnyRole("ADMIN", "HR", "EMPLOYEE", "TEAM_LEADER")
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

                        .requestMatchers(HttpMethod.GET, "/api/notifications/**")
                        .authenticated()

<<<<<<< HEAD
                        // ---------------- ANNOUNCEMENTS ----------------
                        .requestMatchers(HttpMethod.POST, "/api/announcements")
                        .hasAnyRole("ADMIN", "HR")

                        .requestMatchers(HttpMethod.GET, "/api/announcements/all")
                        .hasAnyRole("ADMIN", "HR")

                        .requestMatchers(HttpMethod.PUT, "/api/announcements/**")
                        .hasAnyRole("ADMIN", "HR")

                        .requestMatchers(HttpMethod.DELETE, "/api/announcements/**")
                        .hasAnyRole("ADMIN", "HR")

                        .requestMatchers(HttpMethod.PATCH, "/api/announcements/**")
                        .hasAnyRole("ADMIN", "HR")

                        .requestMatchers(HttpMethod.GET, "/api/announcements", "/api/announcements/**")
                        .authenticated()

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                        // ---------------- EOD ----------------
                        .requestMatchers(HttpMethod.POST, "/api/eod")
                        .hasAnyRole("EMPLOYEE", "HR", "TEAM_LEADER")

                        .requestMatchers(HttpMethod.POST, "/api/eod/**")
                        .hasAnyRole("HR", "ADMIN", "TEAM_LEADER")

                        .requestMatchers(HttpMethod.PUT, "/api/eod/**")
<<<<<<< HEAD
                        .hasAnyRole("ADMIN", "TEAM_LEADER", "EMPLOYEE")
=======
                        .hasAnyRole("ADMIN", "TEAM_LEADER")
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

                        .requestMatchers(HttpMethod.DELETE, "/api/eod/**")
                        .hasAnyRole("ADMIN", "TEAM_LEADER")

                        .requestMatchers(HttpMethod.GET, "/api/eod/**")
                        .authenticated()

                        .requestMatchers("/api/payroll/salary-structure")
                        .hasAnyRole("ADMIN", "HR", "TEAM_LEADER")

<<<<<<< HEAD
                        .requestMatchers("/api/audit-logs/**")
                        .hasAnyRole("ADMIN", "HR")

                        // ---------------- AI ----------------
                        .requestMatchers("/api/ai/**")
                        .authenticated()

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                        // DEFAULT
                        .anyRequest().authenticated())
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(
                        exception -> exception.authenticationEntryPoint((request, response, authException) -> {
<<<<<<< HEAD
                            response.setStatus(HttpStatus.UNAUTHORIZED.value());
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.getWriter().write("{\"message\":\"Authentication is required\"}");
=======
                            throw authException;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                        }))
                .httpBasic(h -> h.disable())
                .formLogin(f -> f.disable());

        return http.build();
    }
}
