package dio.sistemagestaoacademia.config;

import dio.sistemagestaoacademia.service.TokenService;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            TokenService tokenService,
            UsuarioUserDetailsService usuarioUserDetailsService)
            throws Exception {

        JwtAuthenticationFilter jwtFilter =
                new JwtAuthenticationFilter(
                        tokenService,
                        usuarioUserDetailsService
                );

        http
                .csrf(csrf -> csrf.disable())

                // Desabilitar autenticação HTTP Basic.
                .httpBasic(basic -> basic.disable())

                // Desabilitar formulário de login padrão.
                .formLogin(form -> form.disable())

                // Não utilizar sessões HTTP.
                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // Tratamento de erros de autenticação e autorização.
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(
                                (request, response, erro) ->
                                        response.setStatus(
                                                HttpServletResponse.SC_UNAUTHORIZED
                                        )
                        )
                        .accessDeniedHandler(
                                (request, response, erro) ->
                                        response.setStatus(
                                                HttpServletResponse.SC_FORBIDDEN
                                        )
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        // Cadastro de alunos e instrutores.
                        .requestMatchers(HttpMethod.POST,
                                "/api/alunos").permitAll()

                        .requestMatchers(HttpMethod.POST,
                                "/api/instrutores").permitAll()

                        // Endpoints de login.
                        .requestMatchers(HttpMethod.POST,
                                "/api/alunos/login").permitAll()

                        .requestMatchers(HttpMethod.POST,
                                "/api/instrutores/login").permitAll()
                                // Somente instrutores podem buscar alunos pelo nome.
                                .requestMatchers(HttpMethod.GET,
                                        "/api/alunos/nome/*")
                                .hasRole("INSTRUTOR")

                        // Alunos e instrutores podem consultar alunos por ID.
                                .requestMatchers(HttpMethod.GET,
                                        "/api/alunos/*")
                                .hasAnyRole("ALUNO", "INSTRUTOR")

                        // Somente alunos podem atualizar seus próprios cadastros.
                                .requestMatchers(HttpMethod.PUT,
                                        "/api/alunos/*")
                                .hasRole("ALUNO")

                        // Somente instrutores podem criar treinos.
                        .requestMatchers(HttpMethod.POST,
                                "/api/treinos")
                        .hasRole("INSTRUTOR")

                        // Somente instrutores podem alterar treinos.
                        .requestMatchers(HttpMethod.PUT,
                                "/api/treinos/*")
                        .hasRole("INSTRUTOR")

                        // Somente alunos podem consultar seus treinos.
                        .requestMatchers(HttpMethod.GET,
                                "/api/treinos/meus-treinos")
                        .hasRole("ALUNO")

                        // Alunos e instrutores podem solicitar PDFs.
                        .requestMatchers(HttpMethod.GET,
                                "/api/treinos/*/ficha-pdf")
                        .hasAnyRole("ALUNO", "INSTRUTOR")

                        // Demais endpoints exigem autenticação.
                        .anyRequest().authenticated()
                )

                // Registrar o filtro JWT.
                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}