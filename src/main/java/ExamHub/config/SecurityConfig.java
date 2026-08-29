package ExamHub.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http

            // =========================================
            // CSRF
            // =========================================

            .csrf(csrf -> csrf.disable())


            // =========================================
            // AUTHORIZATION
            // =========================================

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    "/",
                    "/login",
                    "/register",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/error"
                ).permitAll()

                .requestMatchers("/admin/**")
                    .hasRole("ADMIN")

                .requestMatchers("/student/**")
                    .hasRole("STUDENT")

                .anyRequest()
                    .authenticated()
            )


            // =========================================
            // LOGIN
            // =========================================

            .formLogin(form -> form

                .loginPage("/login")

                /*
                 * Send ADMIN to admin dashboard
                 * and STUDENT to student dashboard.
                 */
                .successHandler(
                    (request, response, authentication) -> {

                        boolean isAdmin =
                                authentication
                                    .getAuthorities()
                                    .stream()
                                    .anyMatch(
                                        authority ->
                                            authority
                                                .getAuthority()
                                                .equals("ROLE_ADMIN")
                                    );

                        if (isAdmin) {

                            response.sendRedirect(
                                "/admin/dashboard"
                            );

                        } else {

                            response.sendRedirect(
                                "/student/dashboard"
                            );
                        }
                    }
                )

                .failureUrl("/login?error")

                .permitAll()
            )


            // =========================================
            // LOGOUT
            // =========================================

            .logout(logout -> logout

                .logoutUrl("/logout")

                .logoutSuccessUrl("/login?logout")

                .invalidateHttpSession(true)

                .deleteCookies("JSESSIONID")

                .permitAll()
            );


        return http.build();
    }
}