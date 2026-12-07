# Versão 1: modelo inicial

Primeira versão dos modelos, construída apenas a partir da descrição do Product Owner, antes das decisões de implementação. A versão final, que corresponde ao código, está em [`docs/diagramas/`](../). O que mudou entre as duas versões, e por quê, está em [`docs/evolucao-dos-modelos.md`](../../evolucao-dos-modelos.md).

Fontes PlantUML: [`casos-de-uso-v1.puml`](./casos-de-uso-v1.puml) e [`classes-v1.puml`](./classes-v1.puml).

## Diagrama de Casos de Uso (versão 1)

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

    subgraph SM["Sistema de Matrículas"]
        UC01(["UC01 Realizar login"])
        UC02(["UC02 Gerar currículo do semestre"])
        UC03(["UC03 Manter disciplinas"])
        UC04(["UC04 Manter professores"])
        UC05(["UC05 Manter alunos"])
        UC06(["UC06 Matricular-se em disciplina"])
        UC07(["UC07 Cancelar matrícula"])
        UC08(["UC08 Notificar sistema de cobranças"])
        UC09(["UC09 Consultar alunos da disciplina"])
    end

    Usuario --> UC01
    Secretaria --> UC02
    Secretaria --> UC03
    Secretaria --> UC04
    Secretaria --> UC05
    Aluno --> UC06
    Aluno --> UC07
    Professor --> UC09
    UC06 -.->|include| UC08
    UC08 --> Cobrancas
```

## Diagrama de Classes (versão 1)

```mermaid
classDiagram
    direction TB

    class Usuario {
        <<abstract>>
        -String nome
        -String login
        -String senha
        +autenticar(String senha) boolean
    }
    class Aluno {
        -String matricula
        +matricular(Disciplina disciplina, TipoMatricula tipo) void
        +cancelarMatricula(Disciplina disciplina) void
    }
    class Professor {
        +consultarAlunos(Disciplina disciplina) List~Aluno~
    }
    class Secretaria {
        +gerarCurriculo(String semestre) void
        +manterDisciplina(Disciplina disciplina) void
        +manterProfessor(Professor professor) void
        +manterAluno(Aluno aluno) void
    }
    class Curso {
        -String nome
        -int creditos
    }
    class Disciplina {
        -String nome
        -boolean ativa
        -boolean inscricoesAbertas
        +inscrever(Aluno aluno) void
        +verificarAtivacao() void
    }
    class Matricula {
        -TipoMatricula tipo
        -LocalDate data
    }
    class PeriodoMatricula {
        -LocalDate dataInicio
        -LocalDate dataFim
        +estaAberto() boolean
    }
    class SistemaCobrancas {
        <<externo>>
        +notificar(Aluno aluno, List~Disciplina~ disciplinas) void
    }
    class TipoMatricula {
        <<enumeration>>
        OBRIGATORIA
        OPTATIVA
    }

    Usuario <|-- Aluno
    Usuario <|-- Professor
    Usuario <|-- Secretaria
    Curso "1" *-- "1..*" Disciplina : é constituído por
    Professor "1" -- "0..*" Disciplina : leciona
    Aluno "1" -- "0..6" Matricula
    Matricula "0..60" -- "1" Disciplina
    Matricula --> TipoMatricula
    Secretaria ..> PeriodoMatricula : define
    Aluno ..> SistemaCobrancas : é cobrado por
```

Regras registradas nesta versão, todas vindas da descrição do sistema:
- cada aluno faz até 4 matrículas obrigatórias e 2 optativas, somente durante o período de matrícula;
- a disciplina só fica ativa se tiver pelo menos 3 alunos no fim do período;
- com 60 alunos, as inscrições da disciplina são encerradas;
- depois da inscrição, o sistema de cobranças é notificado.
