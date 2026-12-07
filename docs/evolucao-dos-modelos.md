# Evolução dos Modelos

Os modelos do projeto têm duas versões:

| Versão | Onde está | O que representa |
|---|---|---|
| **Versão 1: modelo inicial** | [`docs/diagramas/v1-inicial/`](./diagramas/v1-inicial/) | Modelo construído apenas a partir da descrição do Product Owner, antes das decisões de implementação. |
| **Versão 2: modelo final** | [`docs/diagramas/`](./diagramas/) | Modelo atualizado durante a implementação e alinhado ao código em `backend/src/main/java/br/pucminas/matriculas`. |

As seções abaixo listam o que mudou da versão 1 para a versão 2 e o motivo de cada mudança.

## Casos de uso: de 9 para 16

| Versão 1 | Versão 2 | Motivo |
|---|---|---|
| A matrícula dependia de um período, mas ninguém abria nem encerrava o período. | **UC06 Abrir período** e **UC07 Encerrar período**, da secretaria. | A regra dos 3 alunos vale "no final do período de matrículas". O sistema precisa de um momento definido para aplicá-la. |
| A ativação das disciplinas não aparecia como caso de uso. | **UC08 Ativar ou cancelar disciplinas**, incluído no encerramento (`<<include>>`). | A regra é executada sempre que o período é encerrado. |
| "Matricular-se" incluía a notificação de cobrança. | **UC13 Confirmar inscrição no semestre** inclui **UC14 Notificar sistema de cobranças**. | O enunciado diz "após um aluno se inscrever para um semestre". Notificar a cada clique geraria várias cobranças parciais. A notificação passou a acontecer uma vez, quando o aluno confirma o semestre. |
| Não havia atualização da cobrança. | **UC14** estende **UC07** (`<<extend>>`). | Se uma disciplina cobrada é cancelada no encerramento, a cobrança enviada fica errada e precisa ser refeita. |
| Os cursos não eram mantidos. | **UC02 Manter cursos**. | Toda disciplina e todo aluno pertencem a um curso, então alguém precisa cadastrá-lo. |
| Não havia consulta de cobranças. | **UC09 Consultar cobranças geradas**, da secretaria. | Permite verificar o que foi enviado ao sistema de cobranças. |
| O aluno não consultava nada antes de se matricular. | **UC10 Consultar disciplinas ofertadas** e **UC15 Consultar minhas matrículas**. | O aluno precisa ver as vagas e o que já escolheu para respeitar os limites de 4 + 2. |
| Só o professor consultava os alunos da disciplina. | **UC16** também para a secretaria. O professor só vê as próprias disciplinas. | A secretaria também acompanha as turmas, e o professor não deve ver as turmas de outros professores. |

## Diagrama de classes

| Versão 1 | Versão 2 | Motivo |
|---|---|---|
| `Disciplina.ativa : boolean` e `inscricoesAbertas : boolean`. | `StatusDisciplina` (ABERTA, ENCERRADA, ATIVA, CANCELADA), com `vagas`, `inscritos`, `semestre` e `codigo`. | Dois booleanos não distinguem "lotada durante o período" de "ativa no semestre" ou "cancelada". As constantes `MAXIMO_ALUNOS = 60` e `MINIMO_ALUNOS = 3` deixaram as regras explícitas. |
| `Matricula` com `tipo` e `data`. | `Matricula` com `StatusMatricula` (ATIVA, CANCELADA, DISCIPLINA_CANCELADA), `semestre`, `dataMatricula` e `dataCancelamento`. | Cancelar não apaga a matrícula: o histórico fica guardado, e o aluno vê quando a disciplina dele foi cancelada pela regra dos 3 alunos. |
| `TipoMatricula` só com os valores. | `TipoMatricula.OBRIGATORIA(4)` e `OPTATIVA(2)`, com `getLimite()`. | O limite de cada tipo fica num lugar só, em vez de espalhado pelo código. |
| `SistemaCobrancas` como sistema externo, com `notificar()`. | Interface `SistemaCobrancas`, implementada por `CobrancaService`, mais a entidade `Cobranca` com `ItemCobranca` e `StatusCobranca` (EMITIDA, SUBSTITUIDA, CANCELADA). | O sistema de cobranças real não existe no laboratório. A interface isola a integração, e a cobrança registrada permite demonstrar e conferir a notificação. Uma nova notificação substitui a anterior em vez de apagá-la. |
| Não havia valor de cobrança. | Créditos × R$ 150,00 (`valorPorCredito`). | O enunciado não define valor. Adotamos um valor fixo por crédito, configurável. |
| `PeriodoMatricula` com `dataInicio`, `dataFim` e `estaAberto()`. | Com `semestre`, `aberto`, `dataEncerramento`, `permiteMatricula(data)` e `encerrar()`. | O encerramento passou a ser uma ação da secretaria, e só pode haver um período aberto por vez. |
| `Usuario` com `senha` e `autenticar()`. | `Usuario` abstrato com `senhaHash` (BCrypt) e `Perfil`. A autenticação está em `UsuarioService` e no Spring Security. | A senha não é guardada em texto puro. O perfil define o que cada usuário pode acessar. |
| `Aluno.matricular()`, `Professor.consultarAlunos()` e `Secretaria.manter...()` nas entidades. | Ações nos serviços (`MatriculaService`, `DisciplinaService`, `PeriodoMatriculaService`...). As regras que dependem só do objeto ficaram no modelo: `Disciplina.encerrarPeriodo()`, `Disciplina.atualizarInscritos()`, `PeriodoMatricula.permiteMatricula()`. | Arquitetura em camadas do Spring Boot (controller, service, repository, model). Contar matrículas e salvar no banco exige repositórios, que ficam na camada de serviço. |
| `Curso` composto por `Disciplina`. | `Disciplina` guarda a referência ao `Curso` (`@DocumentReference`), e `Curso.disciplinas` é preenchida pelo serviço. `ItemCobranca` fica embutido na `Cobranca`. | Adaptação ao MongoDB, que guarda documentos em vez de tabelas relacionadas. |
| `Aluno` sem curso. | `Aluno` ligado a um `Curso`. | O aluno só pode se matricular nas disciplinas do próprio curso. |

## Regras acrescentadas na implementação

A especificação não trata destes pontos, então eles foram definidos durante a implementação:
- o aluno só se matricula em disciplinas do próprio curso;
- só existe um período de matrícula aberto por vez;
- uma disciplina tem entre 3 e 60 vagas;
- o login é único entre todos os usuários;
- a mesma disciplina não pode ser escolhida duas vezes pelo mesmo aluno.
