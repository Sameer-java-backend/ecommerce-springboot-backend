package com.project.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import com.project.service.CustomUserDetailsService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
	
	@Autowired
    private CustomUserDetailsService userDetailsService;
	
	@Autowired
    private JwtAuthenticationFilter jwtFilter;

    // Yeh  humare password ko encrypt (hash) karega
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
            	
            	//  Swagger URLs ko allow kiya
                 .requestMatchers("/v3/api-docs","/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()	
            		
                // 1. Public APIs (Bina login ke)
                .requestMatchers("/api/auth/login", "/api/users/register").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/products/all", "/api/products/{id}").permitAll() 
                
                // 2. ADMIN ONLY APIs 
                .requestMatchers(HttpMethod.POST, "/api/products/add").hasAuthority("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/products/update/**").hasAuthority("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/products/delete/**").hasAuthority("ADMIN")
                
                // 3. Baaki saari APIs (Cart, Order) ke liye sirf login hona zaroori hai (Customer ya Admin dono chalenge)
                .anyRequest().authenticated() 
            )
            .addFilterBefore(jwtFilter, org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class);
            
        return http.build();
    }
    
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }
    
    @Bean
    public AuthenticationManager authenticationManagertion(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}