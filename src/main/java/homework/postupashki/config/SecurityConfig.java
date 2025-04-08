package homework.postupashki.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import homework.postupashki.service.CustomUserDetailsService;
import lombok.AllArgsConstructor;

@Configuration
@AllArgsConstructor
@EnableWebSecurity
public class SecurityConfig {

        @Autowired
        private final CustomUserDetailsService appUserService;

        @Bean
        public UserDetailsService userDetailsService() {
                return appUserService;
        }

        @Bean
        public AuthenticationProvider authenticationProvider() {
                DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
                provider.setUserDetailsService(appUserService);
                provider.setPasswordEncoder(passwordEncoder());
                return provider;
        }

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
                return httpSecurity
                        .csrf(csrf -> csrf.disable())
                        .authorizeHttpRequests(registry -> {
                            registry.requestMatchers("/ws/**").permitAll();
                            registry.requestMatchers("/api/**").permitAll();
                            registry.requestMatchers("/css/**", "/js/**").permitAll();
                            registry.requestMatchers("/register", "/css/**", "/js/**").permitAll();
                            registry.anyRequest().authenticated();
                        })
                        .formLogin(httpForm -> {
                            httpForm.loginPage("/login").permitAll();
                            httpForm.defaultSuccessUrl("/index");

                        })
                        .build();
        }

}