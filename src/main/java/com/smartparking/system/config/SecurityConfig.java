/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartparking.system.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 1. TẮT CSRF (Sửa lỗi 403 khi "Execute" POST)
            .csrf(AbstractHttpConfigurer::disable)
            
            // 2. Phân quyền
            .authorizeHttpRequests(authorize -> authorize
                // Cho phép tất cả truy cập vào Swagger UI
                .requestMatchers(
                        "/swagger-ui.html",
                        "/swagger-ui/**", 
                        "/v3/api-docs/**"
                ).permitAll()
                
                // Bất kỳ yêu cầu nào khác (bao gồm /api/parking/**)
                // đều phải được xác thực (phải đăng nhập)
                .anyRequest().authenticated() 
            )
            
            // 3. Sử dụng phương thức đăng nhập HTTP Basic (hiện form đăng nhập)
            .httpBasic(withDefaults());
            
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        // 4. TẠO TÀI KHOẢN ĐỂ ĐĂNG NHẬP
        // Bạn sẽ dùng tài khoản này trên Swagger
        UserDetails user = User.withDefaultPasswordEncoder()
            .username("user")
            .password("password")
            .roles("USER")
            .build();

        return new InMemoryUserDetailsManager(user);
    }
}
