package homework.postupashki.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import homework.postupashki.service.AuthService;
import homework.postupashki.service.RedisAuthFilter;
import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final AuthService authService;

    private final RedisAuthFilter redisAuthFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .addFilterBefore(redisAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .formLogin(login -> login.disable())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .deleteCookies("X-Session-ID")
                        .invalidateHttpSession(true)
                        .permitAll()
                        .addLogoutHandler((request, response, authentication) -> {
                            String sessionId = "some-session-id";
                            if (sessionId != null) {
                                authService.logout("session:" + sessionId);
                            }
                        }))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/logout", "/login?logout").permitAll()
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-resources/**", "/webjars/**",
                        "/openapi.yml", "/").permitAll()
                        .requestMatchers("/login", "/register").permitAll()
                        .requestMatchers("/css/**", "/js/**").permitAll()
                        .requestMatchers("/submit-code", "/check-result/**").authenticated()
                        .anyRequest().authenticated());

        return http.build();
    }
}
