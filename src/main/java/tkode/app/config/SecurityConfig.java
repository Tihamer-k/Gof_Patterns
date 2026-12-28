package tkode.app.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            ObjectProvider<FirebaseTokenVerifier> tokenVerifierProvider,
            ObjectMapper objectMapper
    ) throws Exception {
        FirebaseTokenVerifier verifier = tokenVerifierProvider.getIfAvailable(() -> token -> Optional.empty());

        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin())
                        .contentTypeOptions(cto -> {})
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health/**", "/actuator/info").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/meta", "/api/v1/patterns/**", "/api/v1/quizzes/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/patterns/*/execute", "/api/v1/quizzes/evaluate").permitAll()
                        .requestMatchers("/api/v1/me").authenticated()
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll()
                )
                .exceptionHandling(ex -> ex.authenticationEntryPoint((request, response, authException) -> {
                    var locale = LocaleSupport.resolve(request, null);
                    ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                            HttpStatus.UNAUTHORIZED,
                            LocaleSupport.tr(
                                    locale,
                                    "Debes iniciar sesión con tu cuenta de Google para acceder a este recurso.",
                                    "You must sign in with your Google account to access this resource."
                            )
                    );
                    problem.setTitle(LocaleSupport.tr(locale, "Autenticación requerida", "Authentication required"));
                    problem.setType(URI.create("https://gof-patterns.dev/errors/unauthorized"));
                    problem.setInstance(URI.create(request.getRequestURI()));
                    response.setStatus(HttpStatus.UNAUTHORIZED.value());
                    response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
                    response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                    objectMapper.writeValue(response.getWriter(), problem);
                }))
                .addFilterBefore(new FirebaseAuthenticationFilter(verifier, objectMapper), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
