# Frontend - Sistema de Matrículas

Interface web em React + Vite do Sistema de Matrículas (LAB03).

## Execução

```bash
cp .env.example .env.local
npm install
npm run dev
```

A aplicação abre em `http://localhost:5173` e consome a API definida em `VITE_API_URL` (padrão `http://localhost:8080`).

## Scripts

| Comando | Descrição |
| --- | --- |
| `npm run dev` | Servidor de desenvolvimento |
| `npm run build` | Build de produção em `dist/` |
| `npm run preview` | Serve o build de produção |
| `npm run lint` | Verificação com ESLint |

## Estrutura

```
src/
  api.js                       cliente HTTP (fetch + autenticação Basic)
  util.js                      formatação e rótulos de status
  App.jsx                      sessão e menu por perfil
  components/
    ui.jsx                     modal, alertas, badges, indicadores
    AlunosDaDisciplina.jsx     lista de alunos matriculados em uma disciplina
  pages/
    Login.jsx                  autenticação
    secretaria/                período, disciplinas, cursos, professores, alunos e cobranças
    aluno/                     matrícula do semestre e histórico
    professor/                 disciplinas do professor e seus alunos
```

## Contas de demonstração

| Usuário | Senha | Perfil |
| --- | --- | --- |
| secretaria | 123456 | Secretaria |
| prof.ana | 123456 | Professor |
| joao | 123456 | Aluno |
