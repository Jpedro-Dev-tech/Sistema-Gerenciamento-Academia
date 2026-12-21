package dio.sistemagestaoacademia.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class TokenService {

    private final SecretKey chave;
    private final long expiracao;

    public TokenService(
            @Value("${jwt.secret}") String segredo,
            @Value("${jwt.expiration}") long expiracao) {

        this.chave = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(segredo)
        );

        this.expiracao = expiracao;
    }

    public String gerarToken(Long id, String perfil) {

        Date agora = new Date();

        Date dataExpiracao = new Date(
                agora.getTime() + expiracao
        );

        return Jwts.builder()
                .subject(id.toString())
                .claim("perfil", perfil)
                .issuedAt(agora)
                .expiration(dataExpiracao)
                .signWith(chave, Jwts.SIG.HS256)
                .compact();
    }

    private Claims extrairClaims(String token) {

        return Jwts.parser()
                .verifyWith(chave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Long extrairId(String token) {
        return Long.valueOf(extrairClaims(token).getSubject());
    }
    public String extrairPerfil(String token) {
        return extrairClaims(token).get("perfil", String.class);
    }

    public boolean validarToken(String token) {

        try {
            Long id = extrairId(token);
            String perfil = extrairPerfil(token);

            return id > 0 &&
                    ("ALUNO".equals(perfil) ||
                            "INSTRUTOR".equals(perfil));

        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}