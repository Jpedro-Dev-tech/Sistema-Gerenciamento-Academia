package dio.sistemagestaoacademia.config;

import dio.sistemagestaoacademia.service.TokenService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final TokenService tokenService;
    private final UsuarioUserDetailsService usuarioUserDetailsService;

    public JwtAuthenticationFilter(
            TokenService tokenService,
            UsuarioUserDetailsService usuarioUserDetailsService) {

        this.tokenService = tokenService;
        this.usuarioUserDetailsService = usuarioUserDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Recuperar o cabeçalho Authorization.
        String authorization = request.getHeader("Authorization");

        // 2. Verificar se existe um token Bearer.
        if (authorization != null &&
                authorization.startsWith("Bearer ") &&
                SecurityContextHolder.getContext()
                        .getAuthentication() == null) {

            String token = authorization.substring(7);

            try {

                // 3. Validar o token e extrair o ID e o perfil.
                if (!tokenService.validarToken(token)) {
                    throw new JwtException("Token inválido.");
                }

                Long id = tokenService.extrairId(token);
                String perfil = tokenService.extrairPerfil(token);

                // 4. Buscar o usuário pelo ID e perfil.
                UserDetails usuario =
                        usuarioUserDetailsService.carregarUsuarioPorId(id, perfil);

                // 5. Verificar se a conta está habilitada.
                if (usuario.isEnabled()
                        && usuario.isAccountNonLocked()
                        && usuario.isAccountNonExpired()
                        && usuario.isCredentialsNonExpired()) {

                    // 6. Criar a autenticação com as permissões.
                    UsernamePasswordAuthenticationToken autenticacao =
                            new UsernamePasswordAuthenticationToken(
                                    usuario,
                                    null,
                                    usuario.getAuthorities()
                            );

                    autenticacao.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    // 7. Registrar o usuário autenticado.
                    SecurityContextHolder.getContext()
                            .setAuthentication(autenticacao);
                }

            } catch (JwtException |
                     IllegalArgumentException |
                     UsernameNotFoundException e) {

                SecurityContextHolder.clearContext();
            }
        }

        // 8. Continuar o processamento da requisição.
        filterChain.doFilter(request, response);
    }
}