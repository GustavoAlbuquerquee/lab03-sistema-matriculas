# Histórias de Usuário: Sistema de Matrículas

Histórias de usuário do LAB03 (DIAW, PUC Minas). Cada história segue o formato **Como &lt;papel&gt;, quero &lt;ação&gt;, para &lt;benefício&gt;** e traz critérios de aceitação verificáveis.

## Papéis

| Papel | Descrição |
| :--- | :--- |
| **Usuário** | Qualquer pessoa com conta no sistema (aluno, professor ou secretaria). |
| **Secretaria** | Gera o currículo de cada semestre e mantém cursos, disciplinas, professores e alunos. |
| **Aluno** | Matricula-se nas disciplinas do semestre durante o período de matrícula. |
| **Professor** | Consulta os alunos matriculados nas disciplinas que leciona. |

## Resumo

| ID | História | Papel | Caso de uso |
| :--- | :--- | :--- | :--- |
| US01 | Realizar login com usuário e senha | Usuário | UC01 Realizar login |
| US02 | Manter cursos | Secretaria | UC02 Manter cursos |
| US03 | Manter disciplinas (currículo do semestre) | Secretaria | UC03 Manter disciplinas |
| US04 | Manter professores | Secretaria | UC04 Manter professores |
| US05 | Manter alunos | Secretaria | UC05 Manter alunos |
| US06 | Abrir período de matrícula | Secretaria | UC06 Abrir período de matrícula |
| US07 | Encerrar período e definir as disciplinas do semestre | Secretaria | UC07, UC08 e UC14 |
| US08 | Consultar cobranças geradas | Secretaria | UC09 Consultar cobranças geradas |
| US09 | Consultar disciplinas ofertadas | Aluno | UC10 Consultar disciplinas ofertadas |
| US10 | Matricular-se em disciplina obrigatória (1ª opção) | Aluno | UC11 Matricular-se em disciplina |
| US11 | Matricular-se em disciplina optativa (alternativa) | Aluno | UC11 Matricular-se em disciplina |
| US12 | Respeitar o limite de 60 alunos por disciplina | Aluno | UC11 Matricular-se em disciplina |
| US13 | Cancelar matrícula | Aluno | UC12 Cancelar matrícula |
| US14 | Confirmar inscrição e notificar o sistema de cobranças | Aluno | UC13 e UC14 |
| US15 | Consultar minhas matrículas | Aluno | UC15 Consultar minhas matrículas |
| US16 | Consultar alunos matriculados nas minhas disciplinas | Professor | UC16 Consultar alunos matriculados |

Todas as histórias estão implementadas no back-end (API REST) e no front-end (React + Vite).

---

## Acesso

### US01: Realizar login com usuário e senha

**Como** usuário (aluno, professor ou secretaria), **quero** entrar no sistema com meu usuário e senha, **para** acessar apenas as funcionalidades do meu perfil.

**Critérios de aceitação**
- Todas as funcionalidades exigem login; não há cadastro público (as contas são criadas pela secretaria).
- A senha é validada no login e armazenada apenas como hash BCrypt; a API nunca devolve a senha.
- Credenciais inválidas exibem "Usuário ou senha inválidos" (HTTP 401).
- Após o login, o menu mostra apenas as telas do perfil: secretaria (período, disciplinas, cursos, professores, alunos e cobranças), aluno (minha matrícula e histórico) e professor (minhas disciplinas).
- Um perfil que tenta acessar um endpoint de outro recebe 403 com "Acesso negado para o seu perfil".
- O usuário pode sair (logout), encerrando a sessão no navegador.

---

## Secretaria

### US02: Manter cursos

**Como** secretaria, **quero** cadastrar, consultar, alterar e excluir cursos, **para** organizar o currículo oferecido pela universidade.

**Critérios de aceitação**
- Cada curso tem nome e número de créditos (maior que zero).
- Não é possível cadastrar dois cursos com o mesmo nome ("Já existe um curso chamado ...").
- A listagem mostra, para cada curso, as disciplinas que o constituem.
- Um curso com disciplinas ou alunos vinculados não pode ser excluído, com mensagem explicando o motivo.

### US03: Manter disciplinas (currículo do semestre)

**Como** secretaria, **quero** cadastrar as disciplinas ofertadas em cada semestre, **para** gerar o currículo que os alunos vão escolher.

**Critérios de aceitação**
- A disciplina tem código, nome, créditos, curso, professor responsável, semestre (formato AAAA/1 ou AAAA/2) e vagas.
- As vagas ficam entre 3 e 60 (padrão 60); valores acima de 60 são recusados com "Cada disciplina pode ter no máximo 60 alunos".
- O código é único dentro do semestre ("Já existe a disciplina ES110 no semestre 2027/1").
- Não é possível ofertar disciplinas em um semestre cujo período de matrícula já foi encerrado.
- Uma disciplina já ativada ou cancelada no encerramento do período não pode ser alterada.
- As vagas não podem ficar abaixo do número de alunos inscritos; o semestre não muda se já houver inscritos.
- Uma disciplina com matrículas registradas não pode ser excluída.
- A secretaria pode ver a lista de alunos inscritos em qualquer disciplina.

### US04: Manter professores

**Como** secretaria, **quero** cadastrar e manter os professores, **para** que eles acessem o sistema e sejam associados às disciplinas.

**Critérios de aceitação**
- O professor tem nome, login e senha (mínimo de 6 caracteres).
- O login é único entre todos os usuários do sistema (alunos, professores e secretaria).
- Na alteração, senha em branco mantém a senha atual.
- Um professor responsável por disciplinas não pode ser excluído.

### US05: Manter alunos

**Como** secretaria, **quero** cadastrar e manter os alunos, **para** que eles possam se matricular.

**Critérios de aceitação**
- O aluno tem nome, número de matrícula, curso, login e senha (mínimo de 6 caracteres).
- Número de matrícula e login são únicos ("Já existe um aluno com a matrícula ...", "O login ... já está em uso").
- Na alteração, senha em branco mantém a senha atual.
- Um aluno com matrículas registradas não pode ser excluído.
- A tela permite buscar por nome, matrícula ou login.

### US06: Abrir período de matrícula

**Como** secretaria, **quero** abrir o período de matrícula de um semestre, **para** que os alunos possam se matricular e cancelar matrículas.

**Critérios de aceitação**
- O período tem semestre, data de início e data de término.
- A data de término deve ser igual ou posterior à de início e não pode estar no passado.
- Só pode existir um período aberto por vez e um único período por semestre.
- Fora do intervalo de datas, a matrícula é recusada ("O período de matrícula de 2027/2 começa em 01/06/2027" ou "... terminou em ...").

### US07: Encerrar período e definir as disciplinas do semestre

**Como** secretaria, **quero** encerrar o período de matrícula, **para** saber quais disciplinas vão ocorrer no semestre seguinte.

**Critérios de aceitação**
- Disciplinas com menos de 3 alunos inscritos passam a **CANCELADA** e suas matrículas ficam com a situação "Disciplina cancelada".
- Disciplinas com 3 ou mais alunos passam a **ATIVA**.
- Após o encerramento, alunos não conseguem mais se matricular nem cancelar ("Não há período de matrícula aberto no momento").
- As cobranças vigentes do semestre que não correspondem mais às matrículas válidas são atualizadas: o sistema de cobranças é notificado novamente e a cobrança anterior fica "Substituída".
- A tela mostra, antes da confirmação, quantas disciplinas serão ativadas e canceladas e, depois, o resumo (disciplinas ativas, canceladas, matrículas canceladas e cobranças atualizadas).
- Um período já encerrado não pode ser encerrado de novo.

### US08: Consultar cobranças geradas

**Como** secretaria, **quero** consultar as notificações enviadas ao sistema de cobranças, **para** acompanhar o que será cobrado de cada aluno.

**Critérios de aceitação**
- A lista mostra aluno, semestre, disciplinas, total de créditos, valor, status (Emitida, Substituída ou Cancelada) e data.
- Por padrão aparecem apenas as cobranças vigentes (Emitida), com opção de ver o histórico completo.
- A tela exibe a quantidade e o valor total das cobranças vigentes.

---

## Aluno

### US09: Consultar disciplinas ofertadas

**Como** aluno, **quero** ver as disciplinas ofertadas no semestre, **para** escolher em quais vou me matricular.

**Critérios de aceitação**
- São listadas as disciplinas do curso do aluno no semestre do período de matrícula atual.
- Para cada disciplina aparecem código, nome, professor, créditos, vagas disponíveis e status (inscrições abertas, lotada, ativa ou cancelada).
- Disciplinas em que o aluno já está matriculado aparecem como "Matriculado".

### US10: Matricular-se em disciplina obrigatória (1ª opção)

**Como** aluno, **quero** me matricular em até 4 disciplinas como primeira opção, **para** garantir as disciplinas obrigatórias do semestre.

**Critérios de aceitação**
- A matrícula só é aceita durante o período aberto e dentro das datas de início e término.
- É permitido no máximo 4 matrículas obrigatórias ativas por semestre; a 5ª é recusada com "Limite atingido: é permitido se matricular em no máximo 4 disciplinas obrigatórias por semestre".
- Só é possível se matricular em disciplinas do próprio curso e do semestre do período.
- O aluno não pode se matricular duas vezes na mesma disciplina ("Você já está matriculado na disciplina ...").
- As mensagens de erro de negócio aparecem na tela.

### US11: Matricular-se em disciplina optativa (alternativa)

**Como** aluno, **quero** me matricular em até 2 disciplinas alternativas, **para** completar o semestre com optativas.

**Critérios de aceitação**
- É permitido no máximo 2 matrículas optativas ativas por semestre; a 3ª é recusada com "Limite atingido: é permitido se matricular em no máximo 2 disciplinas optativas por semestre".
- Os limites de obrigatórias e optativas são independentes (4 + 2).
- Valem as mesmas regras de período, curso, semestre e duplicidade da US10.

### US12: Respeitar o limite de 60 alunos por disciplina

**Como** aluno, **quero** que cada disciplina aceite no máximo 60 inscritos, **para** que as turmas tenham tamanho adequado.

**Critérios de aceitação**
- Quando a disciplina atinge o número de vagas (máximo 60), seu status passa a "Lotada" (`ENCERRADA`) e novas inscrições são recusadas com "As inscrições da disciplina ... estão encerradas: as 60 vagas já foram preenchidas".
- Se um aluno cancelar a matrícula durante o período, a vaga é liberada e a disciplina volta a aceitar inscrições.
- A quantidade de inscritos é sempre recalculada a partir das matrículas ativas.

### US13: Cancelar matrícula

**Como** aluno, **quero** cancelar uma matrícula feita anteriormente, **para** ajustar minhas escolhas durante o período.

**Critérios de aceitação**
- Só é possível cancelar durante o período de matrícula aberto.
- O aluno só cancela as próprias matrículas ("Esta matrícula pertence a outro aluno", HTTP 403).
- Uma matrícula já cancelada não pode ser cancelada de novo.
- O cancelamento libera a vaga e a matrícula aparece como "Cancelada pelo aluno" no histórico.

### US14: Confirmar inscrição e notificar o sistema de cobranças

**Como** aluno, **quero** confirmar minha inscrição no semestre, **para** que o sistema de cobranças seja notificado e eu seja cobrado pelas disciplinas escolhidas.

**Critérios de aceitação**
- A confirmação exige pelo menos uma matrícula ativa e o período aberto.
- Ao confirmar, o Sistema de Matrículas notifica o sistema de cobranças, que gera uma cobrança com as disciplinas, o total de créditos e o valor (créditos × valor por crédito, padrão R$ 150,00).
- Se o aluno alterar as matrículas depois de confirmar, a tela avisa que é preciso confirmar novamente; a nova notificação substitui a cobrança anterior.
- Confirmar de novo sem alterações é recusado ("Sua inscrição em 2027/1 já está confirmada e não houve alterações desde então").

### US15: Consultar minhas matrículas

**Como** aluno, **quero** ver minhas matrículas, **para** acompanhar minha situação no semestre.

**Critérios de aceitação**
- A tela do semestre mostra o período, os contadores de obrigatórias (x/4) e optativas (x/2), a situação da inscrição (pendente, confirmada ou alterada) e a cobrança vigente.
- Cada matrícula mostra disciplina, professor, tipo, situação (ativa, cancelada pelo aluno ou disciplina cancelada) e data.
- O histórico lista todas as matrículas do aluno, agrupadas por semestre, inclusive as canceladas.

---

## Professor

### US16: Consultar alunos matriculados nas minhas disciplinas

**Como** professor, **quero** ver os alunos matriculados em cada disciplina que leciono, **para** me preparar para as turmas.

**Critérios de aceitação**
- O professor vê apenas as disciplinas sob sua responsabilidade, com semestre, status e vagas ocupadas.
- Para cada disciplina, a lista mostra nome e número de matrícula dos alunos, tipo da matrícula (obrigatória ou optativa), situação e data de inscrição.
- Um professor não consegue ver os alunos de disciplinas de outro professor ("Você só pode consultar os alunos das suas disciplinas", HTTP 403).
