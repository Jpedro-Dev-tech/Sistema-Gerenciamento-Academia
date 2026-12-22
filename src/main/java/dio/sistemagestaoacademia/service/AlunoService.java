package dio.sistemagestaoacademia.service;

import dio.sistemagestaoacademia.dto.AlunoAtualizacaoDTO;
import dio.sistemagestaoacademia.dto.AlunoCadastroDTO;
import dio.sistemagestaoacademia.entity.Aluno;
import dio.sistemagestaoacademia.repository.AlunoRepository;
import dio.sistemagestaoacademia.repository.InstrutorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.List;
import dio.sistemagestaoacademia.dto.AlunoRespostaDTO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import dio.sistemagestaoacademia.dto.AlunoLoginDTO;
import dio.sistemagestaoacademia.dto.LoginRespostaDTO;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Service
public class AlunoService {
    private final AlunoRepository alunoRepository;
    private final PasswordEncoder passwordEncoder;
    private final InstrutorRepository instrutorRepository;
    private final TokenService tokenService;

    public AlunoService(AlunoRepository alunoRepository, PasswordEncoder passwordEncoder, InstrutorRepository instrutorRepository, TokenService tokenService) {
        this.alunoRepository = alunoRepository; //Responsável por interagir com o banco de dados para realizar operações relacionadas aos alunos.
        this.passwordEncoder = passwordEncoder; //Responsável por criptografar a senha do aluno antes de salvar no banco de dados.
        this.instrutorRepository = instrutorRepository;
        this.tokenService = tokenService;
    }
    private AlunoRespostaDTO converterParaDTO(Aluno aluno) {

        AlunoRespostaDTO dto = new AlunoRespostaDTO();

        dto.setId(aluno.getId());
        dto.setNome(aluno.getNome());
        dto.setEmail(aluno.getEmail());
        dto.setTelefone(aluno.getTelefone());
        dto.setDataNascimento(aluno.getDataNascimento());
        dto.setSexo(aluno.getSexo());
        dto.setMatricula(aluno.getMatricula());
        dto.setAtivo(aluno.getAtivo());

        return dto;
    }
    private void verificarProprietario(Long id) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuário não autenticado."
            );
        }

        boolean isAluno = authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ALUNO"));

        if (!isAluno) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Acesso não permitido."
            );
        }

        Aluno alunoAutenticado = alunoRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Aluno autenticado não encontrado."
                ));

        if (!alunoAutenticado.getId().equals(id)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você não possui permissão para acessar os dados de outro aluno."
            );
        }
    }
    public AlunoRespostaDTO buscarAlunoPorId(Long id) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isInstrutor = authentication != null
                && authentication.isAuthenticated()
                && authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_INSTRUTOR"));

        if (!isInstrutor) {
            verificarProprietario(id);
        }

        Aluno aluno = alunoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Aluno não encontrado com ID: " + id
                ));

        return converterParaDTO(aluno);
    }
    public List<AlunoRespostaDTO> buscarAlunoPorNome(String nome) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuário não autenticado."
            );
        }

        boolean isInstrutor = authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_INSTRUTOR"));

        if (!isInstrutor) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Apenas instrutores podem buscar alunos pelo nome."
            );
        }

        List<Aluno> alunos = alunoRepository.findByNome(nome);

        return alunos.stream()
                .map(this::converterParaDTO)
                .toList();
    }
    public AlunoRespostaDTO cadastrarAluno(AlunoCadastroDTO dto) {
        if (alunoRepository.existsByEmail(dto.getEmail()) || instrutorRepository.existsByEmail(dto.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Este e-mail já está cadastrado no sistema: " + dto.getEmail()
            ); //interrompe a execução do método e lança uma exceção
        }
        Aluno aluno = new Aluno();
        aluno.setNome(dto.getNome());
        aluno.setEmail(dto.getEmail());
        aluno.setTelefone(dto.getTelefone());
        aluno.setDataNascimento(dto.getDataNascimento());
        aluno.setSexo(dto.getSexo());
        aluno.setMatricula(dto.getMatricula());
        aluno.setSenhaHash(passwordEncoder.encode(dto.getSenha())); //Criptografando a senha do aluno antes de salvar no banco de dados
        aluno.setAtivo(true); //Definindo o status do aluno como ativo
        return converterParaDTO(alunoRepository.save(aluno)); //Salva o aluno no banco de dados e retorna o DTO
        // correspondente e transforma a entidade salva em um DTO de resposta.

    }
    public void deletarAluno(Long id) {
        if(!alunoRepository.existsById(id)) {
            throw new RuntimeException("Aluno não encontrado com ID: " + id);
        }
        alunoRepository.deleteById(id);
    }
    // Verifica se o e-mail pertence a outro aluno ou a um instrutor

    public AlunoRespostaDTO atualizarAluno(Long id, AlunoAtualizacaoDTO dto) {

        // Verifica se o aluno autenticado é o proprietário do cadastro.
        verificarProprietario(id);

        Aluno alunoExistente = alunoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Aluno não encontrado com ID: " + id
                ));

        // Verifica se o e-mail pertence a outro usuário.
        if (alunoRepository.existsByEmailAndIdNot(dto.getEmail(), id)
                || instrutorRepository.existsByEmail(dto.getEmail())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este e-mail já está cadastrado no sistema."
            );
        }

        alunoExistente.setNome(dto.getNome());
        alunoExistente.setEmail(dto.getEmail());
        alunoExistente.setTelefone(dto.getTelefone());
        alunoExistente.setDataNascimento(dto.getDataNascimento());
        alunoExistente.setSexo(dto.getSexo());
        //alunoExistente.setMatricula(dto.getMatricula());

        return converterParaDTO(alunoRepository.save(alunoExistente));
    }
    public LoginRespostaDTO login(AlunoLoginDTO dto) {

        // 1. Buscar o aluno pelo e-mail.
        Aluno aluno = alunoRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "E-mail ou senha inválidos."
                ));

        // 2. Verificar a senha informada.
        if (!passwordEncoder.matches(
                dto.getSenha(), aluno.getSenhaHash())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "E-mail ou senha inválidos."
            );
        }

        // 3. Verificar se o aluno está ativo.
        if (!Boolean.TRUE.equals(aluno.getAtivo())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Aluno inativo."
            );
        }

        // 4. Gerar o token JWT.
        String token = tokenService.gerarToken(aluno.getId(), "ALUNO");

        // 5. Retornar o token.
        return new LoginRespostaDTO(token, "Bearer");
    }
}
