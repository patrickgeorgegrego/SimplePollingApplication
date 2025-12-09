package com.ty.spring;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityConfig {

    // Inject your CustomUserDetailsService (already correctly present in your application)
    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService uds) {
        this.userDetailsService = uds;
    }

    /**
     * Defines the security filter chain for authorization and authentication rules.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            // 1. Authorization Rules (MUST be present for permitAll to work)
            .authorizeHttpRequests(auth -> auth
                // Allow public access to static assets, login page, and the root path (if needed)
                .requestMatchers("/", "/login", "/css/**", "/js/**", "/images/**").permitAll()
                
                // Restrict paths based on roles
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/poll/**").hasRole("CANDIDATE")
                
                // All other requests must be authenticated
                .anyRequest().authenticated() 
            )
            
            // 2. Disable CSRF (temporary for development, or configure properly)
            .csrf(csrf -> csrf.disable()) // Note: Re-enable and configure for production environment
            
            // 3. Form Login Configuration (Uses the custom success handler)
            .formLogin(form -> form
                .loginPage("/login")                    // The controller endpoint for the login form (GET)
                .loginProcessingUrl("/perform_login")   // The URL where the form submits credentials (POST)
                .successHandler(successHandler())       // CRITICAL: Use the role-based handler
                .permitAll()                            // Allow access to the form and processing URL
            )
            
            // 4. Logout Configuration
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );

        // 5. Configure custom UserDetailsService for authentication
        http.userDetailsService(userDetailsService);

        return http.build();
    }
    
    /**
     * Custom handler to redirect users based on their role after successful authentication.
     */
    @Bean
    public AuthenticationSuccessHandler successHandler() {
        return (request, response, authentication) -> {
            for (GrantedAuthority authority : authentication.getAuthorities()) {
                String role = authority.getAuthority();
                if (role.equals("ROLE_ADMIN")) {
                    response.sendRedirect("/admin/dashboard");
                    return;
                }
                if (role.equals("ROLE_CANDIDATE")) {
                    response.sendRedirect("/poll/vote");
                    return;
                }
            }
            // Fallback redirect if role is not found (e.g., redirect to base path)
            response.sendRedirect("/"); 
        };
    }

    /**
     * Defines the PasswordEncoder bean used by Spring Security and DataSeeder.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Exposes the AuthenticationManager bean, required internally by Spring Security.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}