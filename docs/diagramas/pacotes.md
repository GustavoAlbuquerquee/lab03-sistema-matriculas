# Diagrama de Pacotes (Visão Lógica)

Fonte PlantUML: [`pacotes.puml`](./pacotes.puml). A versão abaixo usa Mermaid (flowchart com subgrafos representando os pacotes) para visualização direta no GitHub.

O sistema é dividido em dois subsistemas que conversam por uma API REST:

1. **Backend**: API em Spring Boot organizada em camadas (controller, service, repository, model), com persistência no MongoDB Atlas.
2. **Frontend**: SPA em React + Vite que monta as telas de cada perfil a partir dos dados da API.

```mermaid
flowchart LR
    subgraph FE["Frontend (React + Vite)"]
        direction TB
        subgraph fe_app["app (src)"]
            AP1["main.jsx"]
            AP2["App.jsx"]
        end
        subgraph fe_pages["pages"]
            P0["Login"]
            P1["secretaria: Periodos, Disciplinas, Cursos,<br/>Professores, Alunos, Cobrancas"]
            P2["aluno: MinhaMatricula, Historico"]
            P3["professor: MinhasDisciplinas"]
        end
        subgraph fe_components["components"]
            C1["ui"]
            C2["AlunosDaDisciplina"]
        end
        subgraph fe_api["api (src)"]
            A1["api.js"]
            A2["util.js"]
        end
    end

    subgraph BE["Backend (Spring Boot, br.pucminas.matriculas)"]
        direction TB
        APP["MatriculasApplication"]
        subgraph be_controller["controller"]
            CT1["Auth · Curso · Disciplina · Professor · Aluno"]
            CT2["PeriodoMatricula · Matricula · Cobranca"]
            CT3["GlobalExceptionHandler"]
        end
        subgraph be_service["service"]
            S1["UsuarioService · CursoService · ProfessorService · AlunoService"]
            S2["DisciplinaService · PeriodoMatriculaService · MatriculaService"]
            S3["SistemaCobrancas (interface) ← CobrancaService"]
        end
        subgraph be_repository["repository"]
            R1["Aluno · Professor · Secretaria · Curso"]
            R2["Disciplina · PeriodoMatricula · Matricula · Cobranca"]
        end
        subgraph be_model["model"]
            M1["Usuario · Aluno · Professor · Secretaria"]
            M2["Curso · Disciplina · PeriodoMatricula"]
            M3["Matricula · Cobranca · ItemCobranca"]
            M4["Perfil · StatusDisciplina · TipoMatricula<br/>StatusMatricula · StatusCobranca"]
        end
        subgraph be_dto["dto"]
            D1["Requests e Responses (records)"]
        end
        subgraph be_exception["exception"]
            E1["RegraNegocio · RecursoNaoEncontrado · AcessoNegado"]
        end
        subgraph be_config["config"]
            CF1["SecurityConfig"]
            CF2["DataLoader"]
        end
    end

    DB[("MongoDB Atlas")]

    fe_app -.->|use| fe_pages
    fe_app -.->|use| fe_api
    fe_pages -.->|use| fe_components
    fe_pages -.->|use| fe_api
    fe_components -.->|use| fe_api
    fe_api ==>|"HTTP/JSON (REST + Basic Auth)"| be_controller

    be_controller -.->|use| be_service
    be_controller -.->|use| be_dto
    be_controller -.->|use| be_exception
    be_service -.->|use| be_repository
    be_service -.->|use| be_model
    be_service -.->|use| be_dto
    be_service -.->|use| be_exception
    be_repository -.->|use| be_model
    be_config -.->|use| be_service
    be_config -.->|use| be_repository
    be_repository ==>|"Spring Data MongoDB (MONGODB_URI)"| DB
```

## Responsabilidades dos pacotes

| Pacote | Responsabilidade |
| :--- | :--- |
| `frontend/src/main.jsx`, `App.jsx` | Ponto de entrada do React, controle da sessão e menu conforme o perfil (secretaria, aluno ou professor). |
| `frontend/src/pages` | Telas de cada perfil: `secretaria` (período, disciplinas, cursos, professores, alunos e cobranças), `aluno` (matrícula do semestre e histórico) e `professor` (disciplinas e alunos). |
| `frontend/src/components` | Componentes reutilizáveis (modal, alertas, badges, indicadores e a lista de alunos de uma disciplina). |
| `frontend/src/api.js`, `util.js` | Cliente HTTP (HTTP Basic, tratamento das mensagens de erro da API) e formatação de datas, moeda e status. |
| `controller` | Endpoints REST (`/api/...`). Identificam o usuário autenticado e delegam aos serviços. `GlobalExceptionHandler` converte as exceções em JSON com o campo `message`. |
| `service` | Regras de negócio: limites de matrícula, vagas, período, encerramento, unicidade de login e notificação de cobranças. `SistemaCobrancas` isola o sistema de cobranças externo. |
| `repository` | Acesso ao MongoDB com Spring Data (`MongoRepository`). |
| `model` | Documentos MongoDB e enumerações do domínio, com os métodos de regra que pertencem às entidades. |
| `dto` | Records de requisição (com Bean Validation) e de resposta (`InscricaoResponse`, `EncerramentoResponse`). |
| `exception` | Exceções de negócio traduzidas para 422, 404 e 403. |
| `config` | Segurança (Spring Security, BCrypt, CORS) e carga inicial de dados (`DataLoader`). |
| MongoDB Atlas | Banco de dados em nuvem; localmente, sem `MONGODB_URI`, é usado `mongodb://localhost:27017/matriculas`. |
