package com.authservicejune.authservicejune.config;

import com.authservicejune.authservicejune.service.CustomerUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class AppSecurityConfig {

    private JwtFilter jwtFilter;

    private CustomerUserDetailsService customerUserDetailsService;

    public AppSecurityConfig(JwtFilter jwtFilter, CustomerUserDetailsService customerUserDetailsService) {
        this.jwtFilter = jwtFilter;
        this.customerUserDetailsService = customerUserDetailsService;
    }

    String [] publicEndpoints = {
            "/api/v1/auth/register",
            "/api/v1/auth/login",
    };

    @Bean
    public SecurityFilterChain securityConfig(HttpSecurity http) throws Exception{
        http
                .authorizeHttpRequests(
                req->{
                    req.requestMatchers(publicEndpoints)
                            .permitAll()
                            .requestMatchers("/api/v1/admin/welcome").hasRole("ADMIN")
                            .anyRequest().authenticated();
                }
        ).authenticationProvider(authProvider())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http
                .csrf(csrf -> csrf.disable())
                .build();
    }

    @Bean
    public PasswordEncoder getEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception{
        return configuration.getAuthenticationManager();
    }

    @Bean
    public AuthenticationProvider authProvider(){
        DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider();
        daoAuthenticationProvider.setUserDetailsService(customerUserDetailsService);
        daoAuthenticationProvider.setPasswordEncoder(getEncoder());
        return daoAuthenticationProvider;
    }

}
