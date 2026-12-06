import { useEffect, useRef, useState } from 'react'
import { SESSAO_EXPIRADA, clearCredentials, getToken, me } from './api'
import { IconeSair, Marca } from './components/icones'
import { Loading } from './components/ui'
import Login from './pages/Login'
import Historico from './pages/aluno/Historico'
import MinhaMatricula from './pages/aluno/MinhaMatricula'
import MinhasDisciplinas from './pages/professor/MinhasDisciplinas'
import Alunos from './pages/secretaria/Alunos'
import Cobrancas from './pages/secretaria/Cobrancas'
import Cursos from './pages/secretaria/Cursos'
import Disciplinas from './pages/secretaria/Disciplinas'
import Periodos from './pages/secretaria/Periodos'
import Professores from './pages/secretaria/Professores'
import { PERFIL, iniciais } from './util'

const MENUS = {
  SECRETARIA: [
    { id: 'periodos', label: 'Período de matrícula', componente: Periodos },
    { id: 'disciplinas', label: 'Disciplinas', componente: Disciplinas },
    { id: 'cursos', label: 'Cursos', componente: Cursos },
    { id: 'professores', label: 'Professores', componente: Professores },
    { id: 'alunos', label: 'Alunos', componente: Alunos },
    { id: 'cobrancas', label: 'Cobranças', componente: Cobrancas },
  ],
  ALUNO: [
    { id: 'matricula', label: 'Minha matrícula', componente: MinhaMatricula },
    { id: 'historico', label: 'Histórico', componente: Historico },
  ],
  PROFESSOR: [{ id: 'disciplinas', label: 'Minhas disciplinas', componente: MinhasDisciplinas }],
}

function subtitulo(usuario) {
  if (usuario.perfil === 'ALUNO') {
    return `Aluno · ${usuario.matricula}${usuario.curso ? ` · ${usuario.curso.nome}` : ''}`
  }
  return PERFIL[usuario.perfil] || usuario.perfil
}

export default function App() {
  const [usuario, setUsuario] = useState(() => (getToken() ? undefined : null))
  const [aviso, setAviso] = useState('')
  const [pagina, setPagina] = useState(null)
  const navRef = useRef(null)

  useEffect(() => {
    const nav = navRef.current
    if (!nav || nav.scrollWidth <= nav.clientWidth) return
    const ativo = nav.querySelector('[aria-current="page"]')
    if (!ativo) return
    const destino = ativo.offsetLeft - (nav.clientWidth - ativo.offsetWidth) / 2
    const reduzido = window.matchMedia('(prefers-reduced-motion: reduce)').matches
    nav.scrollTo({ left: Math.max(0, destino), behavior: reduzido ? 'auto' : 'smooth' })
  }, [pagina, usuario])

  useEffect(() => {
    if (usuario !== undefined) return
    me()
      .then(setUsuario)
      .catch(() => {
        clearCredentials()
        setUsuario(null)
      })
  }, [usuario])

  useEffect(() => {
    const expirar = () => {
      setUsuario(null)
      setAviso('Sua sessão expirou ou suas credenciais mudaram. Entre novamente.')
    }
    window.addEventListener(SESSAO_EXPIRADA, expirar)
    return () => window.removeEventListener(SESSAO_EXPIRADA, expirar)
  }, [])

  const entrar = (user) => {
    setAviso('')
    setPagina(null)
    setUsuario(user)
  }

  const sair = () => {
    clearCredentials()
    setUsuario(null)
    setAviso('')
  }

  if (usuario === undefined) {
    return (
      <div className="center-screen">
        <Loading texto="Verificando sessão..." />
      </div>
    )
  }

  if (!usuario) {
    return <Login aviso={aviso} onLogin={entrar} />
  }

  const menu = MENUS[usuario.perfil] || []
  const atual = menu.find((m) => m.id === pagina) || menu[0]
  const Pagina = atual?.componente

  return (
    <div className="app">
      <a className="pular" href="#conteudo">
        Pular para o conteúdo
      </a>
      <header className={`topbar${menu.length > 3 ? ' topbar-longa' : ''}`}>
        <div className="topbar-inner">
          <div className="brand">
            <Marca />
            <span className="brand-name">
              Sistema de Matrículas
              <small>Universidade · LAB03</small>
            </span>
          </div>
          <nav className="nav" aria-label="Navegação principal" ref={navRef}>
            {menu.map((m) => (
              <button
                type="button"
                key={m.id}
                className={`nav-item${atual?.id === m.id ? ' active' : ''}`}
                aria-current={atual?.id === m.id ? 'page' : undefined}
                onClick={() => setPagina(m.id)}
              >
                {m.label}
              </button>
            ))}
          </nav>
          <div className="user">
            <span className="avatar" aria-hidden="true">{iniciais(usuario.nome)}</span>
            <div className="user-info">
              <strong>{usuario.nome}</strong>
              <span>{subtitulo(usuario)}</span>
            </div>
            <button type="button" className="btn btn-light btn-sm btn-sair" onClick={sair}>
              <IconeSair tamanho={18} />
              Sair
            </button>
          </div>
        </div>
      </header>

      <main className="content" id="conteudo" tabIndex={-1}>
        {Pagina && <Pagina key={`${usuario.id}-${atual.id}`} usuario={usuario} />}
      </main>

      <footer className="footer">
        <span>LAB03 · Sistema de Matrículas</span>
        <span>DIAW · Engenharia de Software · PUC Minas</span>
      </footer>
    </div>
  )
}
