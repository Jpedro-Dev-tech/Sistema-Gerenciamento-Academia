package dio.sistemagestaoacademia.config;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.authority.AuthorityUtils;

public class UsuarioAutenticado extends User {

    private final Long id;
    private final String perfil;

    public UsuarioAutenticado(
            Long id,
            String email,
            String senhaHash,
            String perfil,
            boolean ativo) {

        super(
                email,
                senhaHash,
                ativo,
                true,
                true,
                true,
                AuthorityUtils.createAuthorityList("ROLE_" + perfil)
        );

        this.id = id;
        this.perfil = perfil;
    }

    public Long getId() {
        return id;
    }

    public String getPerfil() {
        return perfil;
    }
}