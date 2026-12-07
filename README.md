---

# 🎓 Sistema de Matrículas 👨‍💻

> [!NOTE]
> Sistema web para **informatizar as matrículas de uma universidade**: a secretaria gera o currículo do semestre e abre o período de matrícula, os alunos escolhem até **4 disciplinas obrigatórias e 2 optativas**, os professores consultam os alunos de cada disciplina e o **sistema de cobranças** é notificado quando o aluno confirma a inscrição.  
> Trabalho do **LAB03** da disciplina **Desenvolvimento e Integração de Aplicações Web (DIAW)**, Engenharia de Software, PUC Minas.

<table>
  <tr>
    <td width="800px">
      <div align="justify">
        Este <b>README.md</b> documenta o <b>Sistema de Matrículas</b>, desenvolvido no LAB03 da disciplina <i>Desenvolvimento e Integração de Aplicações Web</i>, sob orientação do <a href="https://github.com/joaopauloaramuni">Prof. Dr. João Paulo Carneiro Aramuni</a>. A secretaria mantém cursos, disciplinas, professores e alunos e controla os <b>períodos de matrícula</b>. Durante o período, o <b>aluno</b> se matricula e cancela matrículas; ao encerrar, disciplinas com menos de <b>3 alunos</b> são canceladas e as demais ficam ativas, com limite de <b>60 alunos</b> por disciplina. O <b>professor</b> consulta os alunos matriculados e, ao confirmar a inscrição, o aluno tem suas disciplinas enviadas ao <b>sistema de cobranças</b>. O projeto usa <b>back-end em Spring Boot 4 (Java 25)</b>, <b>front-end em React + Vite</b> e banco <b>MongoDB Atlas</b>, com login obrigatório para todos os perfis, e está documentado com <i>diagrama de casos de uso</i>, <i>histórias de usuário</i>, <i>diagrama de classes</i> e <i>diagrama de pacotes</i>.
      </div>
    </td>
    <td>
      <div>
        <img src="https://joaopauloaramuni.github.io/image/logo_ES_vertical.png" alt="Logo Engenharia de Software PUC Minas" width="120px"/>
      </div>
    </td>
  </tr> 
</table>

---

## 🚧 Status do Projeto

[![Versão](https://img.shields.io/badge/Versão-v1.0.0-blue)](https://github.com/GustavoAlbuquerquee/lab03-sistema-matriculas)
[![Licença](https://img.shields.io/badge/Licença-MIT-blue)](#-licença)
![Status](https://img.shields.io/badge/Status-Protótipo_funcional-brightgreen)

![Java](https://img.shields.io/badge/Java-25-007ec6?style=for-the-badge&logo=openjdk&logoColor=white) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.0-007ec6?style=for-the-badge&logo=springboot&logoColor=white) ![Maven](https://img.shields.io/badge/Maven-Wrapper-007ec6?style=for-the-badge&logo=apachemaven&logoColor=white) ![React](https://img.shields.io/badge/React-19-007ec6?style=for-the-badge&logo=react&logoColor=white) ![Vite](https://img.shields.io/badge/Vite-6-007ec6?style=for-the-badge&logo=vite&logoColor=white) ![MongoDB](https://img.shields.io/badge/MongoDB-Atlas-007ec6?style=for-the-badge&logo=mongodb&logoColor=white) ![GitHub repo size](https://img.shields.io/github/repo-size/GustavoAlbuquerquee/lab03-sistema-matriculas?style=for-the-badge&logo=files) ![GitHub language count](https://img.shields.io/github/languages/count/GustavoAlbuquerquee/lab03-sistema-matriculas?style=for-the-badge&logo=github) ![GitHub last commit](https://img.shields.io/github/last-commit/GustavoAlbuquerquee/lab03-sistema-matriculas?style=for-the-badge&logo=clockify)

---

## 📚 Índice
- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Modelo de Análise](#-modelo-de-análise)
  - [Diagrama de Casos de Uso](#diagrama-de-casos-de-uso)
  - [Histórias de Usuário](#histórias-de-usuário)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
  - [Diagrama de Classes](#diagrama-de-classes)
  - [Diagramas](#diagramas)
  - [Endpoints da API](#endpoints-da-api)
- [Instalação e Execução](#-instalação-e-execução)
  - [Pré-requisitos](#pré-requisitos)
  - [Variáveis de Ambiente](#-variáveis-de-ambiente)
     - [1 Back-end (Spring Boot)](#1-back-end-spring-boot)
     - [2 Front-end (React, Vite)](#2-front-end-react-vite)
     - [3 Exemplos de Variáveis de Ambiente na Vercel](#3-exemplos-de-variáveis-de-ambiente-na-vercel)
  - [Instalação de Dependências](#-instalação-de-dependências)
    - [Front-end (React)](#front-end-react)
    - [Back-end (Spring Boot)](#back-end-spring-boot)
  - [Inicialização do Banco de Dados (MongoDB Atlas)](#-inicialização-do-banco-de-dados-mongodb-atlas)
  - [Como Executar a Aplicação](#-como-executar-a-aplicação)
    - [Terminal 1: Back-end (Spring Boot)](#terminal-1-back-end-spring-boot)
    - [Terminal 2: Front-end (React, Vite)](#terminal-2-front-end-react-vite)
    - [Contas de Teste](#contas-de-teste)
    - [Execução Local Completa com Docker Compose (Incluindo Banco de Dados)](#-execução-local-completa-com-docker-compose-incluindo-banco-de-dados)
- [Deploy](#-deploy)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
  - [Aplicativo Mobile](#-aplicativo-mobile)
  - [Aplicação Web](#-aplicação-web)
  - [Exemplo de saída no Terminal (para Back-end, API, CLI)](#-exemplo-de-saída-no-terminal-para-back-end-api-cli)
- [Testes](#-testes)
- [Documentações utilizadas](#-documentações-utilizadas)
- [Autores](#-autores)
- [Contribuição](#-contribuição)
- [Agradecimentos](#-agradecimentos)
- [Licença](#-licença)

---

## 🔗 Links Úteis
* 🌐 **Demo Online:** ainda não publicada. A aplicação é executada localmente (front-end em `http://localhost:5173` e API em `http://localhost:8080`), conforme a seção [Como Executar a Aplicação](#-como-executar-a-aplicação).
  > 💻 **Descrição:** O projeto é um protótipo acadêmico; não há ambiente de produção hospedado.
* 📱 **Download Mobile:** não se aplica.
  > 📱 **Descrição:** O sistema é exclusivamente web; não há aplicativo mobile.
* 📖 **Documentação:** [Histórias de Usuário](./docs/historias-de-usuario.md) | [Casos de Uso](./docs/diagramas/casos-de-uso.md) | [Diagrama de Classes](./docs/diagramas/classes.md) | [Diagrama de Pacotes](./docs/diagramas/pacotes.md) | [Evolução dos Modelos](./docs/evolucao-dos-modelos.md)
  > 📚 **Descrição:** Documentação de análise e projeto do sistema (UML em PlantUML e Mermaid) e a [tabela de endpoints da API](#endpoints-da-api).

---

## 📝 Sobre o Projeto

O **Sistema de Matrículas** foi desenvolvido como o **Laboratório 03** da disciplina **Desenvolvimento e Integração de Aplicações Web (DIAW)**, do curso de **Engenharia de Software da PUC Minas**, ministrada pelo **Prof. Dr. João Paulo Carneiro Aramuni**.

- **Por que ele existe:** a universidade deseja informatizar o processo de matrículas.
- **Qual problema ele resolve:** centraliza o currículo de cada semestre, controla os períodos de matrícula, aplica automaticamente os limites de matrícula e de vagas, define quais disciplinas vão ocorrer e avisa o sistema de cobranças sobre o que cada aluno deve pagar.
- **Qual o contexto:** acadêmico; exercita modelagem UML (casos de uso, histórias de usuário, classes e pacotes), arquitetura em camadas, autenticação com Spring Security e integração entre uma API REST e um front-end SPA, com persistência em banco NoSQL (MongoDB).
- **Onde ele pode ser utilizado:** em secretarias acadêmicas de faculdades e universidades que fazem matrícula semestral por disciplina.

Regras de negócio contempladas (descrição do Product Owner):

- A **secretaria** gera o currículo de cada semestre e mantém as informações de disciplinas, professores e alunos.
- Cada **curso** tem nome, número de créditos e é constituído por várias **disciplinas**.
- O aluno se matricula em **4 disciplinas como primeira opção (obrigatórias)** e em mais **2 alternativas (optativas)**.
- Há **períodos de matrícula**, e só dentro deles o aluno pode se matricular ou cancelar matrículas feitas anteriormente.
- Uma disciplina só fica **ativa** se, no fim do período, tiver **pelo menos 3 alunos**; caso contrário é **cancelada**.
- Cada disciplina aceita no **máximo 60 alunos**; ao atingir esse número, as inscrições dela são **encerradas**.
- Depois que o aluno se inscreve para um semestre, o **sistema de cobranças é notificado** para cobrá-lo pelas disciplinas daquele semestre.
- **Professores** acessam o sistema para ver os alunos matriculados em cada disciplina.
- **Todos os usuários** (alunos, professores e secretaria) fazem login com usuário e **senha validada**.

---

## ✨ Funcionalidades Principais

- 🔐 **Autenticação:** login com usuário e senha para os três perfis (Spring Security, HTTP Basic, senhas com BCrypt); cada endpoint é protegido por perfil (`SECRETARIA`, `ALUNO`, `PROFESSOR`) e as telas se adaptam ao usuário logado.
- 🏫 **Cursos e currículo:** a secretaria mantém cursos e as disciplinas de cada semestre (código, créditos, professor e vagas de 3 a 60).
- 👥 **Professores e alunos:** cadastro, alteração e exclusão pela secretaria, com login único entre todos os usuários e matrícula única por aluno.
- 📅 **Período de matrícula:** abertura com datas de início e término (um período aberto por vez) e encerramento que **ativa** as disciplinas com 3 ou mais alunos e **cancela** as demais.
- 📝 **Matrícula do aluno:** lista de disciplinas ofertadas com vagas, matrícula como **obrigatória (até 4)** ou **optativa (até 2)**, bloqueio de matrícula repetida e cancelamento dentro do período.
- 🚦 **Controle de vagas:** a disciplina fica **lotada** ao atingir as vagas (máximo 60) e volta a aceitar inscrições se alguém cancelar.
- 💳 **Notificação de cobranças:** ao confirmar a inscrição, o aluno gera uma cobrança (créditos × valor por crédito); alterações posteriores pedem nova confirmação e, no encerramento do período, cobranças com disciplinas canceladas são atualizadas.
- 👩‍🏫 **Área do professor:** disciplinas do professor com a lista de alunos matriculados (nome, matrícula, tipo e situação).
- ⚠️ **Erros de negócio claros:** todas as violações de regra retornam mensagens em português (HTTP 422, 403 ou 404) exibidas na interface.
- 🌱 **Carga inicial:** secretaria, 3 professores, 6 alunos, 1 curso com 9 disciplinas, um período aberto e algumas matrículas criados na primeira execução.

---

## 🧭 Modelo de Análise

### Diagrama de Casos de Uso

Fonte PlantUML: [`docs/diagramas/casos-de-uso.puml`](./docs/diagramas/casos-de-uso.puml). Versão em Mermaid, com a tabela de atores e a rastreabilidade para a API, em [`docs/diagramas/casos-de-uso.md`](./docs/diagramas/casos-de-uso.md).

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

### Histórias de Usuário

Formato: **Como &lt;papel&gt;, quero &lt;ação&gt;, para &lt;benefício&gt;**. A versão completa, com todos os critérios de aceitação, está em [`docs/historias-de-usuario.md`](./docs/historias-de-usuario.md).

| ID | História | Papel | Caso de uso |
| :--- | :--- | :--- | :--- |
| US01 | Realizar login com usuário e senha | Usuário | UC01 |
| US02 | Manter cursos | Secretaria | UC02 |
| US03 | Manter disciplinas (currículo do semestre) | Secretaria | UC03 |
| US04 | Manter professores | Secretaria | UC04 |
| US05 | Manter alunos | Secretaria | UC05 |
| US06 | Abrir período de matrícula | Secretaria | UC06 |
| US07 | Encerrar período e definir as disciplinas do semestre | Secretaria | UC07, UC08, UC14 |
| US08 | Consultar cobranças geradas | Secretaria | UC09 |
| US09 | Consultar disciplinas ofertadas | Aluno | UC10 |
| US10 | Matricular-se em disciplina obrigatória (1ª opção) | Aluno | UC11 |
| US11 | Matricular-se em disciplina optativa (alternativa) | Aluno | UC11 |
| US12 | Respeitar o limite de 60 alunos por disciplina | Aluno | UC11 |
| US13 | Cancelar matrícula | Aluno | UC12 |
| US14 | Confirmar inscrição e notificar o sistema de cobranças | Aluno | UC13, UC14 |
| US15 | Consultar minhas matrículas | Aluno | UC15 |
| US16 | Consultar alunos matriculados nas minhas disciplinas | Professor | UC16 |

**US01: Realizar login.** Como usuário (aluno, professor ou secretaria), quero entrar com usuário e senha, para acessar apenas as funcionalidades do meu perfil.
- Todas as funcionalidades exigem login; a senha é guardada como hash BCrypt e nunca é devolvida pela API.
- Credenciais inválidas exibem "Usuário ou senha inválidos"; acessar recurso de outro perfil retorna 403.

**US02: Manter cursos.** Como secretaria, quero cadastrar, consultar, alterar e excluir cursos, para organizar o currículo.
- Curso tem nome (único) e número de créditos; a listagem mostra as disciplinas que o constituem.
- Curso com disciplinas ou alunos vinculados não pode ser excluído.

**US03: Manter disciplinas.** Como secretaria, quero cadastrar as disciplinas de cada semestre, para gerar o currículo que os alunos vão escolher.
- Disciplina tem código (único no semestre), nome, créditos, curso, professor, semestre (AAAA/1 ou AAAA/2) e vagas entre 3 e 60.
- Não é possível ofertar disciplina em semestre já encerrado nem alterar disciplina já ativada ou cancelada.

**US04: Manter professores.** Como secretaria, quero manter os professores, para que acessem o sistema e sejam associados às disciplinas.
- Login único entre todos os usuários e senha com no mínimo 6 caracteres; senha em branco na alteração mantém a atual.
- Professor responsável por disciplinas não pode ser excluído.

**US05: Manter alunos.** Como secretaria, quero manter os alunos, para que possam se matricular.
- Aluno tem nome, número de matrícula (único), curso, login (único) e senha.
- Aluno com matrículas registradas não pode ser excluído.

**US06: Abrir período de matrícula.** Como secretaria, quero abrir o período de matrícula de um semestre, para que os alunos se matriculem.
- Término igual ou posterior ao início e não no passado; apenas um período aberto por vez e um por semestre.
- Fora das datas, a matrícula é recusada com mensagem informando quando o período começa ou terminou.

**US07: Encerrar período.** Como secretaria, quero encerrar o período, para saber quais disciplinas vão ocorrer no semestre seguinte.
- Disciplinas com menos de 3 alunos ficam CANCELADAS (e suas matrículas, "Disciplina cancelada"); as demais ficam ATIVAS.
- Depois do encerramento não há mais matrícula nem cancelamento; cobranças com disciplinas canceladas são atualizadas no sistema de cobranças.

**US08: Consultar cobranças.** Como secretaria, quero consultar as notificações enviadas ao sistema de cobranças, para acompanhar o que será cobrado.
- A lista mostra aluno, semestre, disciplinas, créditos, valor, status (Emitida, Substituída ou Cancelada) e data, com o total vigente.

**US09: Consultar disciplinas ofertadas.** Como aluno, quero ver as disciplinas ofertadas no semestre, para escolher minhas matrículas.
- São listadas as disciplinas do meu curso no semestre do período, com professor, créditos, vagas disponíveis e status.

**US10: Matricular-se em disciplina obrigatória.** Como aluno, quero me matricular em até 4 disciplinas como primeira opção, para garantir as obrigatórias do semestre.
- Só dentro do período aberto, em disciplinas do meu curso e do semestre; não posso me matricular duas vezes na mesma disciplina.
- A 5ª obrigatória é recusada com "Limite atingido: é permitido se matricular em no máximo 4 disciplinas obrigatórias por semestre".

**US11: Matricular-se em disciplina optativa.** Como aluno, quero me matricular em até 2 disciplinas alternativas, para completar o semestre.
- A 3ª optativa é recusada; os limites de obrigatórias e optativas são independentes (4 + 2).

**US12: Limite de 60 alunos.** Como aluno, quero que cada disciplina aceite no máximo 60 inscritos, para que as turmas tenham tamanho adequado.
- Ao atingir as vagas, a disciplina fica "Lotada" e novas inscrições são recusadas; um cancelamento no período reabre a vaga.

**US13: Cancelar matrícula.** Como aluno, quero cancelar uma matrícula feita antes, para ajustar minhas escolhas.
- Só durante o período aberto e apenas as próprias matrículas; a vaga é liberada.

**US14: Confirmar inscrição.** Como aluno, quero confirmar minha inscrição no semestre, para que o sistema de cobranças seja notificado.
- Exige ao menos uma matrícula ativa; gera cobrança com disciplinas, créditos e valor (créditos × R$ 150,00 por padrão).
- Alterações depois da confirmação pedem nova confirmação, que substitui a cobrança anterior; confirmar sem alterações é recusado.

**US15: Consultar minhas matrículas.** Como aluno, quero ver minhas matrículas, para acompanhar minha situação.
- A tela mostra contadores (x/4 obrigatórias, x/2 optativas), situação da inscrição, cobrança vigente e o histórico por semestre.

**US16: Consultar alunos matriculados.** Como professor, quero ver os alunos matriculados nas disciplinas que leciono, para me preparar para as turmas.
- Vejo apenas minhas disciplinas, com nome e matrícula dos alunos, tipo e situação; disciplinas de outros professores retornam 403.

---

## 🛠 Tecnologias Utilizadas

As seguintes ferramentas, frameworks e bibliotecas foram utilizados na construção deste projeto. Recomenda-se o uso das versões listadas (ou superiores) para garantir a compatibilidade.

### 💻 Front-end

* **Framework/Biblioteca:** React 19
* **Linguagem/Superset:** JavaScript (ES Modules, JSX)
* **Estilização:** CSS puro
* **Gerenciamento de Estado:** hooks do React (`useState`, `useEffect`, `useCallback`); credenciais da sessão no `sessionStorage`
* **Build Tool:** Vite 6

### 🖥️ Back-end

* **Linguagem/Runtime:** Java 25 (JDK 25)
* **Framework:** Spring Boot 4.0.0 (Spring Web MVC, Spring Data MongoDB, Spring Security 7, Bean Validation) + Lombok
* **Banco de Dados:** MongoDB Atlas (MongoDB local como alternativa para desenvolvimento)
* **ODM:** Spring Data MongoDB (`MongoRepository`, `@Document`, `@DocumentReference`)
* **Autenticação:** Spring Security com HTTP Basic, sessão *stateless* e senhas com BCrypt
* **Testes:** JUnit 5, Mockito, AssertJ e Spring MockMvc

### ⚙️ Infraestrutura & DevOps

* **Build:** Maven (Maven Wrapper `./mvnw`) e npm
* **Cloud:** MongoDB Atlas (banco gerenciado)
* **Versionamento:** Git e GitHub

---

## 🏗 Arquitetura

O sistema é dividido em dois subsistemas que se comunicam por uma API REST:

1. **Back-end (API REST em Spring Boot, pacote `br.pucminas.matriculas`)**, organizado em camadas:
   - `controller`: endpoints `/api/...`, que identificam o usuário autenticado e delegam aos serviços; `GlobalExceptionHandler` padroniza os erros em JSON.
   - `service`: regras de negócio (`MatriculaService`, `PeriodoMatriculaService`, `DisciplinaService`, `CursoService`, `AlunoService`, `ProfessorService`, `UsuarioService`). O sistema de cobranças externo é representado pela interface `SistemaCobrancas`, implementada por `CobrancaService`.
   - `repository`: interfaces Spring Data MongoDB.
   - `model`: documentos e enumerações do domínio, com os métodos de regra das próprias entidades (por exemplo, `Disciplina.atualizarInscritos` e `Disciplina.encerrarPeriodo`).
   - Apoio: `dto` (records de requisição e resposta), `exception` (exceções de negócio) e `config` (`SecurityConfig` e `DataLoader`).
2. **Front-end (SPA em React + Vite)**: o `App.jsx` monta o menu conforme o perfil e renderiza as páginas de `pages/secretaria`, `pages/aluno` e `pages/professor` com os dados obtidos pelo cliente HTTP (`api.js`).

**Fluxo de dados:** o navegador envia requisições JSON com `Authorization: Basic base64(login:senha)`; o Spring Security valida a senha (BCrypt) e o perfil exigido pela rota; o `controller` obtém o usuário logado; o `service` aplica as regras (período aberto, limites 4 + 2, vagas, mínimo de 3 alunos, cobrança); o `repository` persiste no MongoDB Atlas; a resposta JSON atualiza a tela. Erros retornam JSON com `timestamp`, `status`, `error`, `message` e `path`, e a mensagem é exibida ao usuário.

**Padrões adotados:** arquitetura em camadas (MVC no back-end), *Repository*, *Service Layer*, DTOs (records Java), herança de `Usuario` (`Aluno`, `Professor`, `Secretaria`) e uma interface de porta (`SistemaCobrancas`) para o sistema externo de cobranças.

**Decisões e trade-offs:**
- Cada tipo de usuário fica em sua coleção (`alunos`, `professores`, `secretarias`); a unicidade do login entre elas é garantida pelo `UsuarioService`.
- Relações entre documentos usam `@DocumentReference` (o documento guarda só o id); a cobrança guarda os itens embutidos, como fotografia do que foi cobrado.
- A quantidade de inscritos é sempre recalculada a partir das matrículas ativas. O MongoDB em instância única não oferece transações, então duas matrículas exatamente simultâneas na última vaga não são serializadas; para um protótipo acadêmico, isso foi considerado aceitável.
- No encerramento do período, as cobranças vigentes são sincronizadas com as matrículas válidas do aluno naquele momento (disciplinas canceladas saem da cobrança).
- A autenticação HTTP Basic sem estado simplifica o protótipo (não há emissão de tokens), mas exige HTTPS em produção.

### Diagrama de Classes

Modelo de domínio (`model`). O diagrama completo, com controllers, serviços, repositórios, DTOs e configuração, está em [`docs/diagramas/classes.puml`](./docs/diagramas/classes.puml) e [`docs/diagramas/classes.md`](./docs/diagramas/classes.md).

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
    }
    class Aluno {
        -String matricula
        -Curso curso
    }
    class Professor
    class Secretaria
    class Curso {
        -String id
        -String nome
        -int creditos
        -List~Disciplina~ disciplinas
    }
    class Disciplina {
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
        +atualizarInscritos(long total) void
        +encerrarPeriodo() void
    }
    class PeriodoMatricula {
        -String semestre
        -LocalDate dataInicio
        -LocalDate dataFim
        -boolean aberto
        +permiteMatricula(LocalDate data) boolean
        +encerrar() void
    }
    class Matricula {
        -Aluno aluno
        -Disciplina disciplina
        -String semestre
        -TipoMatricula tipo
        -StatusMatricula status
        -LocalDateTime dataMatricula
        +isAtiva() boolean
        +cancelar() void
        +cancelarPorDisciplina() void
    }
    class Cobranca {
        -Aluno aluno
        -String semestre
        -List~ItemCobranca~ itens
        -int totalCreditos
        -BigDecimal valorTotal
        -StatusCobranca status
        +adicionarItem(Disciplina d, BigDecimal valorPorCredito) void
        +correspondeA(List~Matricula~ matriculas) boolean
    }
    class ItemCobranca {
        -String codigo
        -String nome
        -int creditos
        -BigDecimal valor
    }
    Usuario <|-- Aluno
    Usuario <|-- Professor
    Usuario <|-- Secretaria
    Aluno "0..*" --> "1" Curso
    Curso "1" -- "0..*" Disciplina : é constituído por
    Disciplina "0..*" --> "1" Professor
    Matricula "0..*" --> "1" Aluno
    Matricula "0..*" --> "1" Disciplina
    Cobranca "0..*" --> "1" Aluno
    Cobranca "1" *-- "1..*" ItemCobranca
    PeriodoMatricula "1" .. "0..*" Disciplina : semestre
```

### Diagramas

Todos os diagramas possuem fonte em **PlantUML** (`.puml`) e versão em **Mermaid** (`.md`), renderizada diretamente pelo GitHub. Os modelos têm duas versões: a **versão 1**, construída apenas a partir da descrição do Product Owner, em [`docs/diagramas/v1-inicial/`](./docs/diagramas/v1-inicial/), e a **versão 2**, final e alinhada ao código, na tabela abaixo. O que mudou entre elas, e por quê, está em [Evolução dos Modelos](./docs/evolucao-dos-modelos.md).

| Artefato | Visualização (Mermaid) | Fonte (PlantUML) |
| :--- | :---: | :---: |
| **Histórias de Usuário** (US01 a US16) | [historias-de-usuario.md](./docs/historias-de-usuario.md) | não se aplica |
| **Diagrama de Casos de Uso** | [casos-de-uso.md](./docs/diagramas/casos-de-uso.md) | [casos-de-uso.puml](./docs/diagramas/casos-de-uso.puml) |
| **Diagrama de Classes** (domínio e camadas) | [classes.md](./docs/diagramas/classes.md) | [classes.puml](./docs/diagramas/classes.puml) |
| **Diagrama de Pacotes** (visão lógica) | [pacotes.md](./docs/diagramas/pacotes.md) | [pacotes.puml](./docs/diagramas/pacotes.puml) |
| **Versão 1: Casos de Uso e Classes** (modelo inicial) | [v1-inicial](./docs/diagramas/v1-inicial/README.md) | [casos-de-uso-v1.puml](./docs/diagramas/v1-inicial/casos-de-uso-v1.puml), [classes-v1.puml](./docs/diagramas/v1-inicial/classes-v1.puml) |
| **Evolução dos Modelos** (versão 1 para versão 2) | [evolucao-dos-modelos.md](./docs/evolucao-dos-modelos.md) | não se aplica |

### Endpoints da API

Base: `http://localhost:8080`. Todas as rotas exigem o cabeçalho `Authorization: Basic base64(login:senha)`.

| Método | Rota | Acesso | Descrição |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/auth/me` | Autenticado | Retorna o usuário logado (usado no login); `401` se as credenciais forem inválidas. |
| `GET` | `/api/periodos/atual` | Autenticado | Período aberto ou, se não houver, o mais recente; `204` se não existir nenhum. |
| `GET` | `/api/periodos` | Secretaria | Lista os períodos de matrícula. |
| `POST` | `/api/periodos` | Secretaria | Abre um período (`semestre`, `dataInicio`, `dataFim`). |
| `PATCH` | `/api/periodos/{id}/encerrar` | Secretaria | Encerra o período: ativa disciplinas com 3 ou mais alunos, cancela as demais e atualiza cobranças. |
| `GET`, `POST` | `/api/cursos` | Secretaria | Lista (com disciplinas) e cadastra cursos (`nome`, `creditos`). |
| `GET`, `PUT`, `DELETE` | `/api/cursos/{id}` | Secretaria | Consulta, altera e exclui um curso. |
| `GET`, `POST` | `/api/disciplinas` | Secretaria | Lista e cadastra disciplinas (`codigo`, `nome`, `creditos`, `cursoId`, `professorId`, `semestre`, `vagas`). |
| `PUT`, `DELETE` | `/api/disciplinas/{id}` | Secretaria | Altera e exclui uma disciplina. |
| `GET` | `/api/disciplinas/{id}/alunos` | Professor responsável ou secretaria | Alunos matriculados na disciplina. |
| `GET` | `/api/disciplinas/minhas` | Professor | Disciplinas do professor logado. |
| `GET` | `/api/disciplinas/ofertadas` | Aluno | Disciplinas do curso do aluno no semestre do período atual. |
| `GET`, `POST` | `/api/professores` | Secretaria | Lista e cadastra professores (`nome`, `login`, `senha`). |
| `GET`, `PUT`, `DELETE` | `/api/professores/{id}` | Secretaria | Consulta, altera (senha em branco mantém a atual) e exclui. |
| `GET`, `POST` | `/api/alunos` | Secretaria | Lista e cadastra alunos (`nome`, `login`, `senha`, `matricula`, `cursoId`). |
| `GET`, `PUT`, `DELETE` | `/api/alunos/{id}` | Secretaria | Consulta, altera e exclui. |
| `GET` | `/api/matriculas` | Aluno | Histórico de matrículas do aluno. |
| `POST` | `/api/matriculas` | Aluno | Matricula em uma disciplina (`disciplinaId`, `tipo`: `OBRIGATORIA` ou `OPTATIVA`). |
| `PATCH` | `/api/matriculas/{id}/cancelar` | Aluno | Cancela uma matrícula própria durante o período. |
| `GET` | `/api/inscricao` | Aluno | Resumo do semestre: período, matrículas, contadores, cobrança vigente e se a inscrição está confirmada. |
| `POST` | `/api/inscricao/confirmar` | Aluno | Confirma a inscrição e notifica o sistema de cobranças (retorna a cobrança gerada). |
| `GET` | `/api/cobrancas` | Secretaria | Cobranças geradas (vigentes e histórico). |

---

## 🔧 Instalação e Execução

### Pré-requisitos

* **Java JDK:** versão **25** (necessário para o **Back-end Spring Boot**)
* **Node.js:** versão LTS (v20.x ou superior) (necessário para o **Front-end React**)
* **Gerenciador de Pacotes:** npm
* **Conta no MongoDB Atlas** (ou um MongoDB local na porta 27017 para desenvolvimento)
* **Docker** (opcional): apenas se preferir subir um MongoDB local em contêiner

> [!TIP]
> O `pom.xml` usa `java.version` 25, como pede o enunciado. O código não usa recursos exclusivos do Java 22 ou superior; quem tiver apenas o JDK 21 pode compilar e testar com `./mvnw -Djava.version=21 test`.

---

### 🔑 Variáveis de Ambiente

#### 1 Back-end (Spring Boot)

Configure estas variáveis como **variáveis de ambiente do sistema** antes de iniciar o back-end. Elas são lidas pelo `backend/src/main/resources/application.properties`. O arquivo [`.env.example`](./.env.example) mostra os nomes esperados (sem nenhum segredo).

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `MONGODB_URI` | *Connection string* do MongoDB (Atlas ou local), incluindo o nome do banco. | `mongodb+srv://<usuario>:<senha>@<cluster>.mongodb.net/matriculas?retryWrites=true&w=majority` |
| `CORS_ALLOWED_ORIGINS` | Origens liberadas no CORS, separadas por vírgula (opcional). | `http://localhost:5173` |
| `VALOR_POR_CREDITO` | Valor cobrado por crédito na notificação de cobrança (opcional, padrão `150.00`). | `150.00` |

> [!NOTE]
> Se `MONGODB_URI` **não** for definida, a aplicação usa `mongodb://localhost:27017/matriculas`. Nunca versione a URI real do Atlas: ela contém usuário e senha do banco.

```bash
export MONGODB_URI="mongodb+srv://<usuario>:<senha>@<cluster>.mongodb.net/matriculas?retryWrites=true&w=majority"
```

No PowerShell:

```powershell
$env:MONGODB_URI = "mongodb+srv://<usuario>:<senha>@<cluster>.mongodb.net/matriculas?retryWrites=true&w=majority"
```

#### 2 Front-end (React, Vite)

Opcionalmente, crie um arquivo **`.env.local`** na pasta `frontend` (por exemplo, copiando o `frontend/.env.example`). Sem ele, o front-end usa `http://localhost:8080`.

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `VITE_API_URL` | URL base do Back-end Spring Boot (sem `/api`). | `http://localhost:8080` |

```
VITE_API_URL=http://localhost:8080
```

> 💡 **Localização:** o arquivo deve ficar em **`/frontend/.env.local`**. Variáveis em projetos **Vite** precisam começar com `VITE_` para ficarem disponíveis no código do cliente.

---

#### 3 Exemplos de Variáveis de Ambiente na Vercel

O projeto ainda não está publicado. Caso o front-end seja hospedado na Vercel (Project Settings, Environment Variables), basta configurar:

```
VITE_API_URL=https://sua-api-publicada.exemplo.com
```

> **Obs:** nesse cenário, a origem do front-end publicado também precisa ser incluída em `CORS_ALLOWED_ORIGINS` no servidor da API.

---

### 📦 Instalação de Dependências

1.  **Clone o Repositório:**

```bash
git clone https://github.com/GustavoAlbuquerquee/lab03-sistema-matriculas.git
cd lab03-sistema-matriculas
```

2.  **Instale as Dependências (Monorepo):**

#### Front-end (React)

```bash
cd frontend
npm install
cd ..
```

#### Back-end (Spring Boot)

O back-end usa o **Maven Wrapper** (`./mvnw`; no Windows, `mvnw.cmd`):

```bash
cd backend
./mvnw clean install
cd ..
```

---

### 💾 Inicialização do Banco de Dados (MongoDB Atlas)

O projeto utiliza **MongoDB hospedado no Atlas**:

1. Crie uma conta e um cluster gratuito (M0) em [mongodb.com/atlas](https://www.mongodb.com/atlas).
2. Em **Database Access**, crie um usuário de banco com senha; em **Network Access**, libere o IP da máquina que vai rodar a API.
3. Em **Connect, Drivers**, copie a *connection string*, troque `<usuario>` e `<senha>` e acrescente o nome do banco (`/matriculas`) antes do `?`.
4. Defina a variável `MONGODB_URI` com essa string (veja [Variáveis de Ambiente](#-variáveis-de-ambiente)).
5. **Coleções e índices:** não há ação manual. O Spring Data cria as coleções e os índices únicos na inicialização (`spring.data.mongodb.auto-index-creation=true`), e o `DataLoader` insere os dados iniciais quando ainda não existe nenhuma secretaria.

Alternativa com MongoDB local via Docker:

```bash
docker run -d --name matriculas-mongo -p 27017:27017 mongo:7
```

---

### ⚡ Como Executar a Aplicação

Execute a aplicação em modo de desenvolvimento em **dois terminais separados**.

#### Terminal 1: Back-end (Spring Boot)

Com o **JDK 25** configurado e a variável `MONGODB_URI` definida (ou um MongoDB local ativo):

```bash
cd backend
./mvnw spring-boot:run
```
🚀 *O Back-end estará disponível em **http://localhost:8080**.*

---

#### Terminal 2: Front-end (React, Vite)

```bash
cd frontend
npm install
npm run dev
```
🎨 *O Front-end estará disponível em **http://localhost:5173** (origem liberada no CORS da API).*

---

#### Contas de Teste

Criadas automaticamente pelo `DataLoader` na primeira execução (banco sem secretaria cadastrada). As senhas valem apenas para o protótipo local.

| Perfil | Usuário | Senha | Descrição |
| :--- | :--- | :--- | :--- |
| Secretaria | `secretaria` | `123456` | Secretaria Acadêmica: cadastros, período de matrícula e cobranças. |
| Professor | `prof.ana` | `123456` | Ana Paula Ribeiro (ES101, ES104 e ES107). |
| Professor | `prof.carlos` | `123456` | Carlos Eduardo Lima (ES102, ES105 e ES108). |
| Professor | `prof.marina` | `123456` | Marina Costa Alves (ES103, ES106 e ES109). |
| Aluno | `joao` | `123456` | João Pedro Silva (2025001), já matriculado em ES101, ES102 e ES104. |
| Aluno | `maria` | `123456` | Maria Fernanda Souza (2025002), matriculada em ES101, ES104 e ES107 (optativa). |
| Aluno | `pedro` | `123456` | Pedro Henrique Costa (2025003), matriculado em ES101 e ES102. |
| Aluno | `ana.clara` | `123456` | Ana Clara Martins (2025004), matriculada em ES104 e ES108 (optativa). |
| Aluno | `lucas` | `123456` | Lucas Oliveira Santos (2025005), sem matrículas. |
| Aluno | `beatriz` | `123456` | Beatriz Almeida Rocha (2025006), sem matrículas. |

Também são criados o curso **Engenharia de Software** (240 créditos), 9 disciplinas (ES101 a ES109) no próximo semestre e um **período de matrícula aberto** de hoje até daqui a 30 dias. Com as matrículas iniciais, ES101 e ES104 já têm 3 alunos e ES102 tem 2, o que permite demonstrar o cancelamento por falta de alunos ao encerrar o período.

---

#### 🐳 Execução Local Completa com Docker Compose (Incluindo Banco de Dados)

O projeto **não utiliza Docker Compose**: o banco de dados fica no MongoDB Atlas e o back-end e o front-end são executados diretamente com `./mvnw` e `npm`, como descrito acima. Para um MongoDB local, use o comando `docker run` da seção [Inicialização do Banco de Dados](#-inicialização-do-banco-de-dados-mongodb-atlas).

---

## 🚀 Deploy

1.  **Build do Projeto:**

```bash
cd frontend
npm run build

cd ../backend
./mvnw clean package
```

2.  **Configuração do Ambiente de Produção:** defina `MONGODB_URI` (Atlas) e `CORS_ALLOWED_ORIGINS` no servidor da API e `VITE_API_URL` no build do front-end. Sirva a API via HTTPS (a autenticação é HTTP Basic).

3.  **Execução em Produção:**

```bash
java -jar backend/target/matriculas-0.0.1-SNAPSHOT.jar

npm install -g serve
serve -s frontend/dist
```

---

## 📂 Estrutura de Pastas

```
.
├── README.md                         # 📘 Documentação principal do projeto.
├── .env.example                      # 🔑 Nomes das variáveis do back-end (sem segredos).
├── docs/                             # 📚 Documentação de análise e projeto
│   ├── historias-de-usuario.md       # 📝 Histórias de usuário (US01 a US16) com critérios de aceitação.
│   ├── evolucao-dos-modelos.md       # 🔄 O que mudou da versão 1 para a versão 2 dos modelos, e por quê.
│   └── diagramas/                    # 📐 Diagramas UML (PlantUML + Mermaid), versão 2 (final)
│       ├── casos-de-uso.puml / .md   # 🎭 Diagrama de casos de uso.
│       ├── classes.puml / .md        # 🧬 Diagrama de classes (domínio e camadas).
│       ├── pacotes.puml / .md        # 📦 Diagrama de pacotes (visão lógica).
│       └── v1-inicial/               # 🗂️ Versão 1: casos de uso e classes a partir da descrição do Product Owner.
│
├── frontend/                         # 📁 Aplicação React + Vite
│   ├── .env.example                  # 🔑 Exemplo de variável VITE_API_URL.
│   ├── index.html                    # 🌐 Página HTML base.
│   ├── vite.config.js                # ⚙️ Configuração do Vite.
│   ├── package.json                  # 📦 Dependências e scripts.
│   └── src/
│       ├── main.jsx                  # 🚪 Ponto de entrada do React.
│       ├── App.jsx                   # 🧭 Sessão e menu conforme o perfil.
│       ├── api.js                    # 🔌 Cliente HTTP da API (Basic Auth).
│       ├── util.js                   # 🛠️ Formatação de datas, moeda e status.
│       ├── components/               # 🧱 UI reutilizável e lista de alunos da disciplina.
│       └── pages/                    # 📄 Login, secretaria/, aluno/ e professor/.
│
└── backend/                          # 📁 API Spring Boot
    ├── pom.xml                       # 🛠️ Build e dependências (Maven).
    ├── mvnw / mvnw.cmd               # 🧰 Maven Wrapper.
    └── src/
        ├── main/java/br/pucminas/matriculas/
        │   ├── MatriculasApplication.java # 🚀 Classe principal.
        │   ├── controller/           # 🎮 Endpoints REST e GlobalExceptionHandler.
        │   ├── service/              # ⚙️ Regras de negócio e SistemaCobrancas.
        │   ├── repository/           # 🗄️ Repositórios Spring Data MongoDB.
        │   ├── model/                # 🧬 Documentos MongoDB e enumerações.
        │   ├── dto/                  # ✉️ Records de requisição e resposta.
        │   ├── exception/            # ⚠️ Exceções de negócio (422, 404, 403).
        │   └── config/               # 🔧 SecurityConfig (segurança/CORS) e DataLoader (dados iniciais).
        ├── main/resources/
        │   └── application.properties    # ⚙️ MongoDB (MONGODB_URI), CORS e valor por crédito.
        └── test/java/                # 🧪 Testes das regras de negócio e da segurança por perfil.
```

---

## 🎥 Demonstração

### 📱 Aplicativo Mobile

Não se aplica: o sistema é uma aplicação web.

### 🌐 Aplicação Web

O menu muda conforme o perfil logado. Principais telas:

| Perfil | Tela | Descrição |
| :--- | :--- | :--- |
| Todos | **Login** | Acesso com usuário e senha; botões de preenchimento rápido com as contas de demonstração. |
| Secretaria | **Período de matrícula** | Abre o período; mostra quantas disciplinas serão ativadas ou canceladas; encerra o período e exibe o resumo. |
| Secretaria | **Disciplinas** | Currículo por semestre com professor, inscritos/vagas e status; cadastro, edição, exclusão e lista de alunos. |
| Secretaria | **Cursos** | Cursos com créditos e as disciplinas que os constituem. |
| Secretaria | **Professores** e **Alunos** | Cadastro, edição e exclusão, com busca de alunos. |
| Secretaria | **Cobranças** | Notificações enviadas ao sistema de cobranças, com total vigente. |
| Aluno | **Minha matrícula** | Contadores 4 + 2, disciplinas ofertadas com vagas, matrícula como obrigatória ou optativa, cancelamento, confirmação da inscrição e cobrança do semestre. |
| Aluno | **Histórico** | Todas as matrículas por semestre, inclusive canceladas. |
| Professor | **Minhas disciplinas** | Disciplinas do professor e a lista de alunos matriculados em cada uma. |

### 💻 Exemplo de Saída no Terminal (para Back-end, API, CLI)

#### 1. Demonstração da API (Exemplo com cURL)

Login (consulta do usuário autenticado) com a conta de teste de um aluno:

```bash
curl -u joao:123456 http://localhost:8080/api/auth/me
```

**Saída Esperada (os ids variam; a senha nunca é devolvida):**
```json
{
  "curso": { "creditos": 240, "id": "...", "nome": "Engenharia de Software" },
  "id": "...",
  "login": "joao",
  "matricula": "2025001",
  "nome": "João Pedro Silva",
  "perfil": "ALUNO"
}
```

---

#### 2. Demonstração do Fluxo de Matrícula

O aluno `lucas` se matricula em 4 obrigatórias; a 5ª é recusada:

```bash
curl -u lucas:123456 -H "Content-Type: application/json" \
     -d '{"disciplinaId":"<id da ES105>","tipo":"OBRIGATORIA"}' \
     http://localhost:8080/api/matriculas
```

**Saída Esperada (HTTP 422):**
```json
{
  "status": 422,
  "error": "Unprocessable Content",
  "message": "Limite atingido: é permitido se matricular em no máximo 4 disciplinas obrigatórias por semestre",
  "path": "/api/matriculas"
}
```

Depois, o aluno confirma a inscrição e a secretaria encerra o período:

```bash
curl -u lucas:123456 -X POST http://localhost:8080/api/inscricao/confirmar

curl -u secretaria:123456 -X PATCH http://localhost:8080/api/periodos/<id do período>/encerrar
```

**Saída Esperada:** a confirmação retorna a cobrança com `"status": "EMITIDA"`, os itens, `totalCreditos` e `valorTotal`. O encerramento retorna `disciplinasAtivas` (3 ou mais alunos), `disciplinasCanceladas` (menos de 3), `matriculasCanceladas` e `cobrancasAtualizadas`; a cobrança do aluno que tinha disciplinas canceladas é substituída por uma nova, só com as disciplinas que vão ocorrer.

---

## 🧪 Testes

### Testes Unitários e de Integração
Os testes do back-end não dependem de banco: os repositórios são substituídos por *mocks* (Mockito) e a camada web é testada com `@WebMvcTest`.

```
cd backend
./mvnw test
```

| Classe de teste | O que verifica |
| :--- | :--- |
| `MatriculaServiceTest` (19 testes) | Matrícula com sucesso; bloqueio da 5ª obrigatória e da 3ª optativa; optativa permitida com 4 obrigatórias; matrícula repetida; sem período aberto; após a data de término; disciplina lotada; encerramento das inscrições no 60º aluno; outro semestre; outro curso; usuário que não é aluno; cancelamento que reabre a vaga; cancelamento fora do período, de outro aluno ou já cancelado; confirmação que notifica o sistema de cobranças; confirmação sem matrículas ou sem alterações. |
| `PeriodoMatriculaServiceTest` (8 testes) | Abertura de período; segundo período aberto; datas invertidas; semestre repetido; encerramento que cancela disciplinas com menos de 3 alunos e ativa as demais; atualização das cobranças no encerramento (com e sem mudança); encerramento repetido. |
| `CobrancaServiceTest` (4 testes) | Valor por crédito; matrículas canceladas ignoradas; substituição da cobrança anterior; cancelamento quando não há matrículas. |
| `DisciplinaTest` e `PeriodoMatriculaTest` (7 testes) | Regras do próprio domínio: limite de vagas, reabertura, mínimo de 3 alunos e janela de datas do período. |
| `SegurancaPorPerfilTest` (7 testes) | 401 sem login; 403 entre perfis; 422 com a mensagem da regra de negócio; 400 com a mensagem de validação. |

*Ferramentas utilizadas: JUnit 5, Mockito, AssertJ e Spring MockMvc (45 testes).*

### Testes End-to-End (E2E)
Não há testes E2E automatizados. O fluxo ponta a ponta (login dos três perfis, matrícula, limites 4 + 2, vagas, cancelamento, confirmação, encerramento do período e consulta do professor) pode ser validado manualmente com as [contas de teste](#contas-de-teste) ou com os comandos `curl` da seção [Demonstração](#-exemplo-de-saída-no-terminal-para-back-end-api-cli).

---

## 🔗 Documentações utilizadas

* 📖 **Framework/Biblioteca (Front-end):** [Documentação Oficial do **React**](https://react.dev/reference/react)
* 📖 **Build Tool (Front-end):** [Guia de Configuração do **Vite**](https://vitejs.dev/config/)
* 📖 **Framework (Back-end):** [Documentação Oficial do **Spring Boot**](https://docs.spring.io/spring-boot/index.html)
* 📖 **Segurança:** [Documentação do **Spring Security**](https://docs.spring.io/spring-security/reference/index.html)
* 📖 **Persistência:** [Documentação do **Spring Data MongoDB**](https://docs.spring.io/spring-data/mongodb/reference/)
* 📖 **Banco de Dados:** [Documentação do **MongoDB Atlas**](https://www.mongodb.com/docs/atlas/)
* 📖 **Diagramas:** [**PlantUML**](https://plantuml.com/) e [**Mermaid**](https://mermaid.js.org/)
* 📖 **Guia de Estilo:** [**Conventional Commits** (Padrão de Mensagens)](https://www.conventionalcommits.org/en/v1.0.0/)
* 📖 **Documentação Interna:** [Histórias de Usuário](./docs/historias-de-usuario.md) e [Diagramas](./docs/diagramas/)

---

## 👥 Autores

| 👤 Nome | 🖼️ Foto | :octocat: GitHub | 📤 Gmail |
|---------|----------|-----------------|-----------|
| Gustavo Albuquerque | <div align="center"><img src="https://github.com/GustavoAlbuquerquee.png" width="70px" height="70px"></div> | <div align="center"><a href="https://github.com/GustavoAlbuquerquee"><img src="https://joaopauloaramuni.github.io/image/github6.png" width="50px" height="50px"></a></div> | <div align="center"><a href="mailto:gustavoalbuquerque807@gmail.com"><img src="https://joaopauloaramuni.github.io/image/gmail3.png" width="50px" height="50px"></a></div> |

**Professor:** [Prof. Dr. João Paulo Carneiro Aramuni](https://github.com/joaopauloaramuni), Desenvolvimento e Integração de Aplicações Web (DIAW), Engenharia de Software, PUC Minas.

---

## 🤝 Contribuição

1.  Faça um `fork` do projeto.
2.  Crie uma branch para sua feature (`git checkout -b feature/minha-feature`).
3.  Faça commit das suas mudanças (`git commit -m 'feat: adiciona nova funcionalidade X'`). **(Utilize [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/))**
4.  Faça o `push` para a branch (`git push origin feature/minha-feature`).
5.  Abra um **Pull Request (PR)**.

> [!IMPORTANT]
> 📝 **Regras:** mantenha a arquitetura em camadas (controller, service, repository, model) e atualize as histórias de usuário e os diagramas em `docs/` ao alterar regras de negócio ou o modelo de domínio.

---

## 🙏 Agradecimentos

* [**Engenharia de Software PUC Minas**](https://www.instagram.com/engsoftwarepucminas/) - Pelo apoio institucional, estrutura acadêmica e fomento à inovação e boas práticas de engenharia.
* [**Prof. Dr. João Paulo Carneiro Aramuni**](https://github.com/joaopauloaramuni) - Pela orientação na disciplina de **Desenvolvimento e Integração de Aplicações Web** e pelo template de documentação utilizado neste README.

---

## 📄 Licença

Este projeto é distribuído sob a **[Licença MIT](https://opensource.org/licenses/MIT)**.

---
