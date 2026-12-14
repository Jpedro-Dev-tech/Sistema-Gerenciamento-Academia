# TopFit — Sistema de Gestão de Academia

Projeto de Trabalho de Conclusão de Curso (TCC) em Análise e Desenvolvimento de Sistemas, voltado à academia TopFit, em Coelho Neto – MA.

## Sobre o projeto

O sistema web centraliza a gestão de fichas de treino, avaliações antropométricas e frequência dos alunos. A gamificação, por meio de check-ins, pontuação e ranking, busca incentivar a regularidade na prática de exercícios. A solução substitui processos dispersos por uma plataforma com acesso diferenciado para alunos e instrutores.

## Funcionalidades

| Módulo | Funcionalidades |
|---|---|
| Alunos | Cadastro, autenticação, consulta, atualização e gerenciamento de dados |
| Instrutores | Cadastro mediante código de aceitação da academia, autenticação e gerenciamento de treinos |
| Exercícios | Cadastro e gerenciamento do catálogo de exercícios |
| Treinos | Fichas digitais vinculadas ao aluno e ao instrutor, organização de exercícios, séries, repetições, cargas e acompanhamento de conclusão |
| Avaliações antropométricas | Registro de medidas, cálculo de IMC, percentual de gordura e massa magra |
| Check-in | Registro diário de frequência e atribuição de pontos |
| Ranking | Classificação mensal por pontuação, mantendo alunos empatados na mesma posição |
| Relatórios | Geração de documentos PDF |

## Arquitetura

Foi adotada uma arquitetura cliente-servidor, com back-end monolítico modular organizado em camadas. A API REST permite a comunicação entre o front-end e o servidor por HTTP, utilizando JSON para a troca de dados. A persistência é realizada em um banco relacional PostgreSQL.

![Arquitetura do sistema TopFit](arquitetura.png)

A imagem é uma representação conceitual da arquitetura documentada, não um levantamento automático do código-fonte.

| Camada/pacote | Responsabilidade |
|---|---|
| `config` | Configurações da aplicação e segurança |
| `controller` | Recebimento de requisições HTTP e retorno de respostas |
| `dto` | Transporte de dados entre a API e o cliente, evitando exposição direta das entidades |
| `service` | Regras de negócio, validações e coordenação das operações |
| `repository` | Acesso ao banco por Spring Data JPA |
| `entity` | Entidades e relacionamentos mapeados pelo Hibernate |
| `exception` | Tratamento de exceções |

Fluxo típico: cliente → segurança → controller → service → repository → PostgreSQL. A resposta retorna ao cliente pelas camadas da aplicação.

## Tecnologias utilizadas

- **Back-end:** Java 25, Spring Boot 4.1.1, Spring Security, Spring Data JPA, Hibernate e Lombok.
- **Build:** Gradle (adotado após a migração do Maven).
- **Banco de dados:** PostgreSQL e pgAdmin.
- **Front-end:** HTML, CSS, JavaScript e Bootstrap.
- **Relatórios:** OpenPDF.
- **Testes:** JUnit 5 e Postman.
- **Prototipação e modelagem:** Figma, Draw.io e dbdiagram.io.
- **Versionamento:** Git e GitHub.
- **Ambiente de desenvolvimento:** IntelliJ IDEA, Visual Studio Code e navegador Chrome.

## Modelagem de dados

O Diagrama de Classes UML e o Diagrama Entidade-Relacionamento (DER) foram utilizados como referências oficiais para a implementação.

| Entidade | Tabela | Responsabilidade |
|---|---|---|
| Aluno | `alunos` | Dados cadastrais e acesso do aluno |
| Instrutor | `instrutores` | Dados profissionais e acesso do instrutor |
| Exercicio | `exercicios` | Catálogo de exercícios |
| Treino | `treinos` | Ficha associada ao aluno e instrutor |
| ItemTreino | `itens_treino` | Exercício da ficha, ordem, séries, repetições, carga e conclusão |
| AvaliacaoAntropometrica | `avaliacoes_antropometricas` | Medidas e indicadores corporais |
| CheckIn | `check_ins` | Frequência e pontuação |
| Ranking | `rankings` | Período de classificação |

Um aluno pode possuir vários treinos e check-ins. Cada treino está associado a um aluno e a um instrutor e pode possuir vários itens; cada item referencia um exercício.

## Segurança e regras de negócio

- Autenticação HTTP Basic com Spring Security, conforme o estado documentado no TCC. JWT foi previsto, mas não consta como implementado nessa versão.
- Armazenamento de senhas por hash BCrypt, sem exposição do hash nos DTOs de resposta.
- Controle de acesso por perfil de aluno e instrutor.
- RF03: cadastro de instrutores condicionado ao código de aceitação configurado pela academia.
- RN09: alunos com pontuação igual permanecem na mesma posição do ranking.
- Avaliação antropométrica baseada no protocolo Jackson e Pollock de sete dobras cutâneas. O IMC é calculado por peso dividido pela altura ao quadrado; a massa magra é estimada a partir do peso e percentual de gordura.

## Execução local

### Pré-requisitos

JDK 25, PostgreSQL, Git e IntelliJ IDEA. Utilize o Gradle Wrapper do projeto.

1. Clone o repositório e abra a pasta do back-end no IntelliJ IDEA.
2. Crie o banco `academia_db` no PostgreSQL.
3. Ajuste `src/main/resources/application.properties` com as credenciais locais e o código de aceitação da academia. Exemplo de configuração de desenvolvimento:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/academia_db
spring.datasource.username=${DB_USER:postgres}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
```

Não versione senhas ou códigos reais. Configure `DB_PASSWORD` no ambiente de execução. A opção `ddl-auto=update` é destinada ao desenvolvimento local.

4. Execute a classe principal pelo botão Run do IntelliJ ou pelo terminal na pasta do back-end:

```powershell
.\gradlew.bat bootRun
```

Em Linux/macOS: `./gradlew bootRun`.

5. A API estará disponível, na configuração local registrada, em `http://localhost:8080`. Abra o front-end no navegador conforme a organização dos arquivos do repositório.

## API REST

Exemplos de rotas de alunos registradas durante o desenvolvimento:

| Método | Rota | Operação |
|---|---|---|
| POST | `/api/alunos` | Cadastrar aluno |
| GET | `/api/alunos/{id}` | Consultar por ID |
| GET | `/api/alunos?nome=...` | Consultar por nome |
| PUT | `/api/alunos/{id}` | Atualizar aluno |

A rota `POST /api/itens-treino` também foi trabalhada durante o desenvolvimento. A relação completa de endpoints e suas permissões deve ser conferida nos controllers da versão final.

## Testes e validação

Foram realizados testes funcionais de cadastro, login, criação de treinos, avaliações, check-in, ranking, consultas e geração de PDF. O Postman foi utilizado para testar manualmente as requisições da API. O JUnit 5 foi utilizado no contexto dos testes automatizados.

Para executar a suíte existente:

```powershell
.\gradlew.bat test
```

A avaliação de usabilidade foi planejada com o System Usability Scale (SUS), composto por dez afirmações em escala Likert, complementado por perguntas abertas. Não são apresentados aqui resultados quantitativos não confirmados.

### Pontos de revisão registrados durante o desenvolvimento

- Compatibilidade do campo `sexo` com a coluna `varchar(1)` (utilizar valores compatíveis, como `M` e `F`).
- Autorização de alterações nos itens de treino exclusivamente pelo instrutor responsável.
- Revisão dos testes de regras de negócio, incluindo RN02, permissões e RNF07.

Esses pontos são registros históricos de revisão; o estado atual depende de conferência no código final.

## Metodologia de desenvolvimento e Vibe Coding

O desenvolvimento foi conduzido de maneira incremental, passando pela análise de requisitos, prototipação, modelagem UML/DER, implementação, integração e testes.

O **Vibe Coding** é mencionado como referência complementar à prática de desenvolvimento assistido por inteligência artificial. A interação em linguagem natural com ferramentas de IA apoiou atividades como elaboração de código, explicação de conceitos, identificação de erros e organização das etapas de implementação. A abordagem não substitui a compreensão técnica, a revisão humana, a validação das regras de negócio nem os testes do software.

## Referências técnicas

- Documento acadêmico do projeto: *TCC segunda entrega.pdf*.
- Andrej Karpathy (2025). Divulgação do conceito de Vibe Coding em publicação no X: https://x.com/karpathy/status/1886192184808149383
- Spring Boot: https://spring.io/projects/spring-boot
- Spring Security: https://spring.io/projects/spring-security
- Spring Data JPA: https://spring.io/projects/spring-data-jpa
- PostgreSQL: https://www.postgresql.org/docs/
- Gradle: https://docs.gradle.org/
- Jackson e Pollock: protocolo antropométrico de sete dobras cutâneas.

## Contexto acadêmico

Projeto desenvolvido para fins acadêmicos, com aplicação voltada à gestão de academia e incentivo à frequência dos alunos. A autoria, instituição, orientação e licença devem ser preenchidas conforme os dados oficiais do repositório e do TCC.
