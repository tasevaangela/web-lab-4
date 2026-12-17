package mk.ukim.finki.wp.lab.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class WebSecurityConfig {

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {

        UserDetails admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin"))
                .roles("ADMIN")
                .build();

        UserDetails john = User.builder()
                .username("john.smith")
                .password(passwordEncoder.encode("john123"))
                .roles("INSTRUCTOR")
                .build();

        UserDetails emily = User.builder()
                .username("emily.johnson")
                .password(passwordEncoder.encode("emily123"))
                .roles("INSTRUCTOR")
                .build();

        UserDetails david = User.builder()
                .username("david.brown")
                .password(passwordEncoder.encode("david123"))
                .roles("INSTRUCTOR")
                .build();

        UserDetails user1 = User.builder()
                .username("user1")
                .password(passwordEncoder.encode("user1"))
                .roles("USER")
                .build();

        UserDetails user2 = User.builder()
                .username("user2")
                .password(passwordEncoder.encode("user2"))
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(
                admin, john, emily, david, user1, user2
        );
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/h2/**", "/servlet/**")
                )
                .headers(headers -> headers
                        .frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin)
                )
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/",
                                "/login",
                                "/error",
                                "/access-denied",
                                "/css/**"
                        ).permitAll()

                        .requestMatchers(HttpMethod.GET, "/workshops").permitAll()

                        .requestMatchers(
                                "/workshops/workshop-form",
                                "/workshops/add"
                        ).hasAnyRole("ADMIN", "INSTRUCTOR")

                        .requestMatchers(
                                "/workshops/workshop-form/**",
                                "/workshops/edit/**"
                        ).hasAnyRole("ADMIN", "INSTRUCTOR")

                        .requestMatchers("/workshops/delete/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST, "/registration").hasRole("USER")
                        .requestMatchers("/my-registrations/**").hasRole("USER")

                        .requestMatchers("/my-workshops/**").hasRole("INSTRUCTOR")

                        .requestMatchers("/h2/**", "/servlet/**").hasRole("ADMIN")

                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/access-denied")
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .successHandler((request, response, authentication) -> {

                            boolean isInstructor = authentication.getAuthorities().stream()
                                    .anyMatch(a -> a.getAuthority().equals("ROLE_INSTRUCTOR"));

                            response.sendRedirect(
                                    isInstructor ? "/my-workshops" : "/workshops"
                            );
                        })
                        .failureUrl("/login?error")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }
}
