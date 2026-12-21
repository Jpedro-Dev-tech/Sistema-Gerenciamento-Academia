package dio.sistemagestaoacademia.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginRespostaDTO {

    private String token;
    private String tipo;
}