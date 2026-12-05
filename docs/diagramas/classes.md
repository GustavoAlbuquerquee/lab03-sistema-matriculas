# Diagrama de Classes

Fonte PlantUML: [`classes.puml`](./classes.puml) (contém dois diagramas: `classes`, com o modelo de domínio, e `classes-camadas`, com controllers, serviços, repositórios, DTOs, configuração e exceções). As versões abaixo usam Mermaid para visualização direta no GitHub e refletem o código em `backend/src/main/java/br/pucminas/matriculas`.

## 1. Modelo de domínio (`model`)

```mermaid
classDiagram
    direction TB

    class Usuario {
        <<abstract>>
        -String id
        -String login
        -String senhaHash
        -String nome
        -Perfil perfil
        #Usuario(Perfil perfil)
    }

    class Aluno {
        -String matricula
        -Curso curso
        +Aluno()
    }

    class Professor {
        +Professor()
    }

    class Secretaria {
        +Secretaria()
    }

    class Curso {
        -String id
        -String nome
        -int creditos
        -List~Disciplina~ disciplinas
    }

    class Disciplina {
        +int MAXIMO_ALUNOS$
        +int MINIMO_ALUNOS$
        -String id
        -String codigo
        -String nome
        -int creditos
        -Curso curso
        -Professor professor
        -String semestre
        -int vagas
        -int inscritos
        -StatusDisciplina status
        +getVagasDisponiveis() int
        +aceitaInscricoes() boolean
        +emPeriodoDeInscricao() boolean
        +atualizarInscritos(long total) void
        +encerrarPeriodo() void
    }

    class PeriodoMatricula {
        -String id
        -String semestre
        -LocalDate dataInicio
        -LocalDate dataFim
        -boolean aberto
        -LocalDateTime dataEncerramento
        +permiteMatricula(LocalDate data) boolean
        +encerrar() void
    }

    class Matricula {
        -String id
        -Aluno aluno
        -Disciplina disciplina
        -String semestre
        -TipoMatricula tipo
        -StatusMatricula status
        -LocalDateTime dataMatricula
        -LocalDateTime dataCancelamento
        +isAtiva() boolean
        +cancelar() void
        +cancelarPorDisciplina() void
    }

    class Cobranca {
        -String id
        -Aluno aluno
        -String semestre
        -List~ItemCobranca~ itens
        -int totalCreditos
        -BigDecimal valorTotal
        -StatusCobranca status
        -LocalDateTime dataGeracao
        +adicionarItem(Disciplina disciplina, BigDecimal valorPorCredito) void
        +correspondeA(List~Matricula~ matriculas) boolean
        +substituir() void
        +cancelar() void
    }

    class ItemCobranca {
        -String disciplinaId
        -String codigo
        -String nome
        -int creditos
        -BigDecimal valor
    }

    class Perfil {
        <<enumeration>>
        ALUNO
        PROFESSOR
        SECRETARIA
    }

    class StatusDisciplina {
        <<enumeration>>
        ABERTA
        ENCERRADA
        ATIVA
        CANCELADA
    }

    class TipoMatricula {
        <<enumeration>>
        OBRIGATORIA(4)
        OPTATIVA(2)
        +getLimite() int
        +getDescricaoPlural() String
    }

    class StatusMatricula {
        <<enumeration>>
        ATIVA
        CANCELADA
        DISCIPLINA_CANCELADA
    }

    class StatusCobranca {
        <<enumeration>>
        EMITIDA
        SUBSTITUIDA
        CANCELADA
    }

    Usuario <|-- Aluno
    Usuario <|-- Professor
    Usuario <|-- Secretaria
    Usuario --> Perfil

    Aluno "0..*" --> "1" Curso : curso
    Curso "1" -- "0..*" Disciplina : é constituído por
    Disciplina "0..*" --> "1" Professor : professor
    Disciplina --> StatusDisciplina
    Matricula "0..*" --> "1" Aluno : aluno
    Matricula "0..*" --> "1" Disciplina : disciplina
    Matricula --> TipoMatricula
    Matricula --> StatusMatricula
    Cobranca "0..*" --> "1" Aluno : aluno
    Cobranca "1" *-- "1..*" ItemCobranca : itens
    Cobranca --> StatusCobranca
    PeriodoMatricula "1" .. "0..*" Disciplina : semestre
    PeriodoMatricula "1" .. "0..*" Matricula : semestre
```

### Mapeamento no MongoDB

| Classe | Coleção | Observações |
| :--- | :--- | :--- |
| `Aluno`, `Professor`, `Secretaria` | `alunos`, `professores`, `secretarias` | Herdam de `Usuario` (abstrata, sem coleção própria). `login` tem índice único; a unicidade entre as três coleções é garantida pelo `UsuarioService`. A senha é guardada apenas como hash BCrypt (`senhaHash`) e nunca é devolvida pela API. |
| `Curso` | `cursos` | `disciplinas` é `@Transient`: a relação é persistida em `Disciplina.curso` e a lista é montada pelo `CursoService`. |
| `Disciplina` | `disciplinas` | Índice único composto `codigo + semestre`. `curso` e `professor` são `@DocumentReference` (o documento guarda apenas o id). |
| `PeriodoMatricula` | `periodos` | `semestre` com índice único; no máximo um período aberto por vez (regra no serviço). |
| `Matricula` | `matriculas` | `aluno` e `disciplina` são `@DocumentReference`; índice composto `aluno + semestre`. |
| `Cobranca` | `cobrancas` | `itens` são documentos embutidos (`ItemCobranca`), uma fotografia das disciplinas cobradas no momento da notificação. |

### Regras de negócio no modelo

| Regra | Onde |
| :--- | :--- |
| Máximo de 60 alunos; ao atingir as vagas, a disciplina passa a `ENCERRADA` e volta a `ABERTA` se uma vaga for liberada no período | `Disciplina.atualizarInscritos` |
| No encerramento do período, disciplina com menos de 3 alunos fica `CANCELADA`; as demais ficam `ATIVA` | `Disciplina.encerrarPeriodo` |
| Matrícula e cancelamento só dentro do período aberto | `PeriodoMatricula.permiteMatricula` e `PeriodoMatriculaService.exigirPeriodoAberto` |
| Até 4 obrigatórias e 2 optativas por aluno e semestre | `TipoMatricula.getLimite` e `MatriculaService.matricular` |
| Cobrança por créditos (valor por crédito configurável) e substituição da cobrança anterior | `Cobranca.adicionarItem`, `Cobranca.correspondeA` e `CobrancaService.notificarInscricao` |

## 2. Camadas (`controller`, `service`, `repository`)

```mermaid
classDiagram
    direction LR

    class MatriculaController {
        +listar(Authentication auth) List~Matricula~
        +matricular(MatriculaRequest req, Authentication auth) Matricula
        +cancelar(String id, Authentication auth) Matricula
        +inscricao(Authentication auth) InscricaoResponse
        +confirmar(Authentication auth) Cobranca
    }
    class PeriodoMatriculaController {
        +listar() List~PeriodoMatricula~
        +atual() ResponseEntity~PeriodoMatricula~
        +abrir(PeriodoRequest req) PeriodoMatricula
        +encerrar(String id) EncerramentoResponse
    }
    class DisciplinaController {
        +listar() List~Disciplina~
        +ofertadas(Authentication auth) List~Disciplina~
        +minhas(Authentication auth) List~Disciplina~
        +alunos(String id, Authentication auth) List~Matricula~
        +criar(DisciplinaRequest req) Disciplina
        +atualizar(String id, DisciplinaRequest req) Disciplina
        +excluir(String id) void
    }
    class CobrancaController {
        +listar() List~Cobranca~
    }

    class MatriculaService {
        +listarDoAluno(Usuario usuario) List~Matricula~
        +inscricao(Usuario usuario) InscricaoResponse
        +matricular(Usuario usuario, MatriculaRequest req) Matricula
        +cancelar(Usuario usuario, String id) Matricula
        +confirmarInscricao(Usuario usuario) Cobranca
        -exigirAluno(Usuario usuario) Aluno
        -contar(List~Matricula~ matriculas, TipoMatricula tipo) long
    }
    class PeriodoMatriculaService {
        +listar() List~PeriodoMatricula~
        +atual() Optional~PeriodoMatricula~
        +buscarPorSemestre(String semestre) Optional~PeriodoMatricula~
        +buscar(String id) PeriodoMatricula
        +exigirPeriodoAberto() PeriodoMatricula
        +abrir(PeriodoRequest req) PeriodoMatricula
        +encerrar(String id) EncerramentoResponse
        -sincronizarCobrancas(String semestre) int
    }
    class DisciplinaService {
        +listar() List~Disciplina~
        +buscar(String id) Disciplina
        +criar(DisciplinaRequest req) Disciplina
        +atualizar(String id, DisciplinaRequest req) Disciplina
        +excluir(String id) void
        +ofertadas(Usuario usuario) List~Disciplina~
        +doProfessor(Usuario usuario) List~Disciplina~
        +alunosMatriculados(String id, Usuario usuario) List~Matricula~
    }
    class SistemaCobrancas {
        <<interface>>
        +notificarInscricao(Aluno aluno, String semestre, List~Matricula~ matriculas) Optional~Cobranca~
        +buscarVigente(Aluno aluno, String semestre) Optional~Cobranca~
        +listarVigentes(String semestre) List~Cobranca~
        +listar() List~Cobranca~
    }
    class CobrancaService {
        -BigDecimal valorPorCredito
    }
    class UsuarioService {
        +loadUserByUsername(String login) UserDetails
        +buscarPorLogin(String login) Optional~Usuario~
        +atual(Authentication auth) Usuario
        +validarLoginDisponivel(String login) void
        +codificarSenha(String senha) String
    }

    class MatriculaRepository {
        <<interface>>
    }
    class DisciplinaRepository {
        <<interface>>
    }
    class PeriodoMatriculaRepository {
        <<interface>>
    }
    class CobrancaRepository {
        <<interface>>
    }

    MatriculaController --> MatriculaService
    MatriculaController --> UsuarioService
    PeriodoMatriculaController --> PeriodoMatriculaService
    DisciplinaController --> DisciplinaService
    DisciplinaController --> UsuarioService
    CobrancaController --> SistemaCobrancas

    MatriculaService --> MatriculaRepository
    MatriculaService --> DisciplinaRepository
    MatriculaService --> PeriodoMatriculaService
    MatriculaService --> SistemaCobrancas
    PeriodoMatriculaService --> PeriodoMatriculaRepository
    PeriodoMatriculaService --> DisciplinaRepository
    PeriodoMatriculaService --> MatriculaRepository
    PeriodoMatriculaService --> SistemaCobrancas
    DisciplinaService --> DisciplinaRepository
    DisciplinaService --> MatriculaRepository
    DisciplinaService --> PeriodoMatriculaService
    SistemaCobrancas <|.. CobrancaService
    CobrancaService --> CobrancaRepository
```

O diagrama acima destaca o núcleo de matrícula e cobrança. O diagrama completo das camadas (incluindo `CursoService`, `ProfessorService`, `AlunoService`, todos os repositórios com seus métodos, os DTOs, `SecurityConfig`, `DataLoader`, `GlobalExceptionHandler` e as exceções de negócio) está no `classes-camadas` do arquivo [`classes.puml`](./classes.puml).

## Exceções de negócio

| Exceção | HTTP | Exemplo de mensagem |
| :--- | :--- | :--- |
| `RegraNegocioException` | 422 | "Limite atingido: é permitido se matricular em no máximo 4 disciplinas obrigatórias por semestre" |
| `RecursoNaoEncontradoException` | 404 | "Disciplina não encontrada" |
| `AcessoNegadoException` | 403 | "Você só pode consultar os alunos das suas disciplinas" |
