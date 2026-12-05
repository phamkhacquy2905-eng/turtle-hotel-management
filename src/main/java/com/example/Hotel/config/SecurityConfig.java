package com.example.Hotel.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // 1. Phân quyền: Chỉ ADMIN được vào /admin/staff
                        .requestMatchers("/admin/staff/**").hasRole("ADMIN")

                        // 2. Yêu cầu đăng nhập cho tất cả các trang /admin/
                        .requestMatchers("/admin/**").hasAnyRole("ADMIN", "RECEPTIONIST")

                        // 3. Cho phép tất cả truy cập trang chủ (/), trang /rooms,
                        // /login, và các file css/js/images
                        .requestMatchers("/", "/public/**", "/login", "/css/**", "/js/**", "/images/**").permitAll()

                        // 4. Bất kỳ request nào khác cũng cần đăng nhập
                        .anyRequest().authenticated()
                )
                // 5. Cấu hình Form Đăng nhập
                .formLogin(form -> form
                        .loginPage("/login") // Đường dẫn đến trang login.html
                        .loginProcessingUrl("/login") // Spring Security tự xử lý
                        .defaultSuccessUrl("/admin/dashboard", true) // Trang sau khi login thành công
                        .permitAll() // Cho phép tất cả vào trang login
                )
                // 6. Cấu hình Đăng xuất
                .logout(logout -> logout
                        .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .httpBasic(basic -> basic.disable());

        return http.build();
    }
}