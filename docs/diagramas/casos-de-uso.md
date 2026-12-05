# Diagrama de Casos de Uso

Fonte PlantUML: [`casos-de-uso.puml`](./casos-de-uso.puml). A versão abaixo é uma aproximação em Mermaid (flowchart) para visualização direta no GitHub.

```mermaid
flowchart LR
    Usuario(["👤 Usuário"])
    Aluno(["👤 Aluno"])
    Professor(["👤 Professor"])
    Secretaria(["👤 Secretaria"])
    Cobrancas(["🖥️ Sistema de Cobranças"])

    Aluno -.->|generaliza| Usuario
    Professor -.->|generaliza| Usuario
    Secretaria -.->|generaliza| Usuario

    subgraph Sistema["Sistema de Matrículas"]
        UC01(["Realizar login"])
        UC02(["Manter cursos"])
        UC03(["Manter disciplinas<br/>(gerar currículo do semestre)"])
        UC04(["Manter professores"])
        UC05(["Manter alunos"])
        UC06(["Abrir período de matrícula"])
        UC07(["Encerrar período de matrícula"])
        UC08(["Ativar ou cancelar disciplinas<br/>(mínimo de 3 alunos)"])
        UC09(["Consultar cobranças geradas"])
        UC10(["Consultar disciplinas ofertadas"])
        UC11(["Matricular-se em disciplina<br/>(4 obrigatórias + 2 optativas)"])
        UC12(["Cancelar matrícula"])
        UC13(["Confirmar inscrição no semestre"])
        UC14(["Notificar sistema de cobranças"])
        UC15(["Consultar minhas matrículas"])
        UC16(["Consultar alunos matriculados<br/>na disciplina"])
    end

    Usuario --> UC01

    Secretaria --> UC02
    Secretaria --> UC03
    Secretaria --> UC04
    Secretaria --> UC05
    Secretaria --> UC06
    Secretaria --> UC07
    Secretaria --> UC09
    Secretaria --> UC16

    Aluno --> UC10
    Aluno --> UC11
    Aluno --> UC12
    Aluno --> UC13
    Aluno --> UC15

    Professor --> UC16

    UC14 --> Cobrancas

    UC07 -.->|"«include»"| UC08
    UC13 -.->|"«include»"| UC14
    UC14 -.->|"«extend»"| UC07
    UC11 -.->|"«include»"| UC10
```

## Atores

| Ator | Descrição |
| :--- | :--- |
| **Usuário** | Generalização de Aluno, Professor e Secretaria; todo usuário tem login e senha. |
| **Secretaria** | Mantém cursos, disciplinas, professores e alunos, gera o currículo do semestre e abre/encerra o período de matrícula. |
| **Aluno** | Matricula-se em até 4 disciplinas obrigatórias e 2 optativas, cancela matrículas e confirma a inscrição no semestre. |
| **Professor** | Consulta as disciplinas sob sua responsabilidade e os alunos matriculados em cada uma. |
| **Sistema de Cobranças** | Sistema externo notificado pelo Sistema de Matrículas para cobrar o aluno pelas disciplinas do semestre. No protótipo, é representado pela interface `SistemaCobrancas`, implementada por `CobrancaService`. |

## Casos de uso

| Caso de uso | Atores | Histórias | Implementação (API / tela) |
| :--- | :--- | :--- | :--- |
| UC01 Realizar login | Usuário | US01 | `GET /api/auth/me` (HTTP Basic) / Login |
| UC02 Manter cursos | Secretaria | US02 | `GET`/`POST /api/cursos`, `GET`/`PUT`/`DELETE /api/cursos/{id}` / Cursos |
| UC03 Manter disciplinas | Secretaria | US03 | `GET`/`POST /api/disciplinas`, `PUT`/`DELETE /api/disciplinas/{id}` / Disciplinas |
| UC04 Manter professores | Secretaria | US04 | `/api/professores` / Professores |
| UC05 Manter alunos | Secretaria | US05 | `/api/alunos` / Alunos |
| UC06 Abrir período de matrícula | Secretaria | US06 | `POST /api/periodos` / Período de matrícula |
| UC07 Encerrar período de matrícula | Secretaria | US07 | `PATCH /api/periodos/{id}/encerrar` / Período de matrícula |
| UC08 Ativar ou cancelar disciplinas | Secretaria (incluído em UC07) | US07 | `Disciplina.encerrarPeriodo()` chamado por `PeriodoMatriculaService.encerrar` |
| UC09 Consultar cobranças geradas | Secretaria | US08 | `GET /api/cobrancas` / Cobranças |
| UC10 Consultar disciplinas ofertadas | Aluno | US09 | `GET /api/disciplinas/ofertadas` / Minha matrícula |
| UC11 Matricular-se em disciplina | Aluno | US10, US11, US12 | `POST /api/matriculas` / Minha matrícula |
| UC12 Cancelar matrícula | Aluno | US13 | `PATCH /api/matriculas/{id}/cancelar` / Minha matrícula |
| UC13 Confirmar inscrição no semestre | Aluno | US14 | `POST /api/inscricao/confirmar` / Minha matrícula |
| UC14 Notificar sistema de cobranças | Sistema de Cobranças (incluído em UC13, estende UC07) | US14, US07 | `SistemaCobrancas.notificarInscricao` |
| UC15 Consultar minhas matrículas | Aluno | US15 | `GET /api/inscricao`, `GET /api/matriculas` / Minha matrícula e Histórico |
| UC16 Consultar alunos matriculados | Professor, Secretaria | US16 | `GET /api/disciplinas/minhas`, `GET /api/disciplinas/{id}/alunos` / Minhas disciplinas e Disciplinas |

Todos os casos de uso estão implementados no back-end e no front-end. As histórias completas estão em [`../historias-de-usuario.md`](../historias-de-usuario.md).
