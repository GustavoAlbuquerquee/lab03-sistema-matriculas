import { useState } from 'react'
import { login } from '../api'
import { Marca } from '../components/icones'
import { Alert, Field } from '../components/ui'

const CONTAS = [
  { login: 'secretaria', papel: 'Secretaria' },
  { login: 'prof.ana', papel: 'Professora' },
  { login: 'prof.carlos', papel: 'Professor' },
  { login: 'joao', papel: 'Aluno' },
  { login: 'lucas', papel: 'Aluno sem matrículas' },
]

export default function Login({ onLogin, aviso }) {
  const [usuario, setUsuario] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  const handleSubmit = async (e) => {
    e.preventDefault()
    setErro('')
    setEnviando(true)
    try {
      const user = await login(usuario.trim(), senha)
      onLogin(user)
    } catch (err) {
      setErro(err.status === 401 ? 'Usuário ou senha inválidos.' : err.message)
      setEnviando(false)
    }
  }

  const preencher = (conta) => {
    setUsuario(conta)
    setSenha('123456')
    setErro('')
  }

  return (
    <main className="auth-page">
      <section className="auth-intro">
        <div className="brand brand-lg">
          <Marca tamanho={44} />
          <span>Sistema de Matrículas</span>
        </div>
        <h1>Matrícula semestral sem filas e sem papel.</h1>
        <p>
          A secretaria monta o currículo do semestre e abre o período de matrícula. Os alunos escolhem até 4
          disciplinas obrigatórias e 2 optativas, e os professores acompanham quem está inscrito em cada turma.
        </p>
        <ul className="auth-regras">
          <li>Até 60 alunos por disciplina</li>
          <li>Mínimo de 3 alunos para a disciplina acontecer</li>
          <li>Cobrança enviada ao confirmar a inscrição</li>
        </ul>
      </section>

      <div className="auth-mesa">
        <section className="auth-card" aria-labelledby="titulo-entrar">
          <span className="ficha-cota" aria-hidden="true">
            LAB03
          </span>
          <h2 id="titulo-entrar">Entrar</h2>
          <p className="muted">Use seu usuário e senha para acessar.</p>
          <Alert tipo="info">{aviso}</Alert>
          <Alert onClose={() => setErro('')}>{erro}</Alert>
          <form className="form" onSubmit={handleSubmit}>
            <Field label="Usuário">
              <input
                name="usuario"
                value={usuario}
                onChange={(e) => setUsuario(e.target.value)}
                required
                autoComplete="username"
                autoCapitalize="none"
                spellCheck={false}
                autoFocus
              />
            </Field>
            <Field label="Senha">
              <input
                name="senha"
                type="password"
                value={senha}
                onChange={(e) => setSenha(e.target.value)}
                required
                autoComplete="current-password"
              />
            </Field>
            <button
              type="submit"
              className={`btn btn-primary btn-block btn-lg${enviando ? ' is-busy' : ''}`}
              disabled={enviando}
              aria-busy={enviando || undefined}
            >
              {enviando ? 'Entrando...' : 'Entrar'}
            </button>
          </form>
          <div className="hint-box">
            <div className="hint-cabecalho">
              <strong>Contas de demonstração</strong>
              <span className="muted small">Senha de todas: 123456</span>
            </div>
            <div className="chips">
              {CONTAS.map((c) => (
                <button
                  type="button"
                  key={c.login}
                  className="chip"
                  aria-pressed={usuario.trim() === c.login}
                  onClick={() => preencher(c.login)}
                >
                  <b>{c.login}</b> {c.papel}
                </button>
              ))}
            </div>
          </div>
        </section>
      </div>
    </main>
  )
}
