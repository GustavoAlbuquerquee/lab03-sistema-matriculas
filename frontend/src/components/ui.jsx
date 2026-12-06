import { useEffect, useRef, useState } from 'react'
import { createPortal } from 'react-dom'
import { tom } from '../util'
import { FichaEmBranco, IconeErro, IconeFechar, IconeInfo, IconeSucesso } from './icones'

export function Badge({ status, rotulos, className = '' }) {
  return <span className={`badge badge-${tom(status)}${className ? ` ${className}` : ''}`}>{rotulos?.[status] || status}</span>
}

const ICONES_ALERTA = { erro: IconeErro, sucesso: IconeSucesso, info: IconeInfo }

export function Alert({ children, tipo = 'erro', onClose }) {
  if (!children) return null
  const Icone = ICONES_ALERTA[tipo] || IconeInfo
  return (
    <div
      key={typeof children === 'string' ? children : undefined}
      className={`alert alert-${tipo}`}
      role={tipo === 'erro' ? 'alert' : 'status'}
    >
      <Icone className="alert-icone" />
      <span className="alert-texto">{children}</span>
      {onClose && (
        <button type="button" className="alert-close" onClick={onClose} aria-label="Fechar">
          <IconeFechar tamanho={18} />
        </button>
      )}
    </div>
  )
}

export function Loading({ texto = 'Carregando...' }) {
  return (
    <div className="loading" role="status">
      <span className="loading-ficha" aria-hidden="true">
        <span />
        <span />
        <span />
        <span />
      </span>
      <span className="loading-texto">{texto}</span>
    </div>
  )
}

export function Empty({ titulo, children }) {
  return (
    <div className="empty">
      <FichaEmBranco />
      <strong>{titulo}</strong>
      {children && <p>{children}</p>}
    </div>
  )
}

export function PageHeader({ titulo, descricao, children }) {
  return (
    <div className="page-header">
      <div className="page-titulo">
        <h1>{titulo}</h1>
        {descricao && <p className="muted">{descricao}</p>}
      </div>
      {children && <div className="page-actions">{children}</div>}
    </div>
  )
}

const FOCAVEIS = 'a[href], button:not([disabled]), input:not([disabled]), select:not([disabled]), textarea:not([disabled]), [tabindex]:not([tabindex="-1"])'

export function Modal({ titulo, onClose, children, largo = false }) {
  const caixa = useRef(null)

  useEffect(() => {
    const onKey = (e) => {
      if (e.key === 'Escape') onClose()
    }
    document.addEventListener('keydown', onKey)
    const overflow = document.body.style.overflow
    document.body.style.overflow = 'hidden'
    return () => {
      document.removeEventListener('keydown', onKey)
      document.body.style.overflow = overflow
    }
  }, [onClose])

  useEffect(() => {
    const anterior = document.activeElement
    const no = caixa.current
    const campo = no?.querySelector('.modal-body input, .modal-body select')
    const fino = window.matchMedia('(pointer: fine)').matches
    const alvo = campo && fino ? campo : no
    alvo?.focus({ preventScroll: true })
    return () => {
      if (anterior instanceof HTMLElement && document.contains(anterior)) anterior.focus({ preventScroll: true })
    }
  }, [])

  const prender = (e) => {
    if (e.key !== 'Tab' || !caixa.current) return
    const itens = [...caixa.current.querySelectorAll(FOCAVEIS)]
    if (itens.length === 0) return
    const primeiro = itens[0]
    const ultimo = itens[itens.length - 1]
    if (e.shiftKey && (document.activeElement === primeiro || document.activeElement === caixa.current)) {
      e.preventDefault()
      ultimo.focus()
    } else if (!e.shiftKey && document.activeElement === ultimo) {
      e.preventDefault()
      primeiro.focus()
    }
  }

  return createPortal(
    <div className="modal-backdrop" onMouseDown={(e) => e.target === e.currentTarget && onClose()}>
      <div
        ref={caixa}
        className={`modal${largo ? ' modal-lg' : ''}`}
        role="dialog"
        aria-modal="true"
        aria-label={titulo}
        tabIndex={-1}
        onKeyDown={prender}
      >
        <header className="modal-header">
          <h2>{titulo}</h2>
          <button type="button" className="icon-btn" onClick={onClose} aria-label="Fechar">
            <IconeFechar />
          </button>
        </header>
        <div className="modal-body">{children}</div>
      </div>
    </div>,
    document.body,
  )
}

export function Confirm({ titulo, mensagem, confirmarLabel = 'Confirmar', perigo = false, onConfirm, onClose }) {
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  const confirmar = async () => {
    setErro('')
    setEnviando(true)
    try {
      await onConfirm()
    } catch (err) {
      setErro(err.message)
      setEnviando(false)
    }
  }

  return (
    <Modal titulo={titulo} onClose={onClose}>
      <Alert onClose={() => setErro('')}>{erro}</Alert>
      <div className="confirm-text">{mensagem}</div>
      <div className="form-actions">
        <button type="button" className="btn btn-ghost" onClick={onClose} disabled={enviando}>
          Voltar
        </button>
        <button
          type="button"
          className={`btn ${perigo ? 'btn-danger' : 'btn-primary'}${enviando ? ' is-busy' : ''}`}
          onClick={confirmar}
          disabled={enviando}
          aria-busy={enviando || undefined}
        >
          {enviando ? 'Aguarde...' : confirmarLabel}
        </button>
      </div>
    </Modal>
  )
}

export function Field({ label, children, hint, full = false }) {
  return (
    <label className={`field${full ? ' field-full' : ''}`}>
      <span className="field-label">{label}</span>
      {children}
      {hint && <span className="field-hint">{hint}</span>}
    </label>
  )
}

function Vagas({ usado, limite }) {
  const total = Math.max(0, Number(limite) || 0)
  return (
    <span className={`slots${usado >= total && total > 0 ? ' slots-cheio' : ''}`} aria-hidden="true">
      {Array.from({ length: total }, (_, i) => (
        <span key={i} className={i < usado ? 'slot ocupado' : 'slot'} />
      ))}
    </span>
  )
}

export function Stat({ rotulo, valor, detalhe, destaque = false, tom: tomValor, carimbo = false, capacidade }) {
  const classes = ['stat', destaque && 'stat-destaque', tomValor && `stat-${tomValor}`, carimbo && 'stat-carimbo']
    .filter(Boolean)
    .join(' ')
  return (
    <div className={classes}>
      <span className="stat-rotulo">{rotulo}</span>
      <span className="stat-linha">
        <strong className="stat-valor">{valor}</strong>
        {capacidade && <Vagas usado={capacidade.usado} limite={capacidade.limite} />}
      </span>
      {detalhe && <span className="stat-detalhe">{detalhe}</span>}
    </div>
  )
}

export function Lotacao({ inscritos, vagas, minimo = 3 }) {
  const total = Number(vagas) || 0
  const ocupadas = Number(inscritos) || 0
  const pct = total > 0 ? Math.min(100, (ocupadas / total) * 100) : 0
  const marco = total > 0 ? Math.min(100, (minimo / total) * 100) : 0
  return (
    <span
      className={`lotacao${ocupadas >= minimo ? ' lotacao-ok' : ''}`}
      role="img"
      aria-label={`${ocupadas} de ${total} vagas ocupadas. Mínimo de ${minimo} alunos para a disciplina acontecer.`}
    >
      <span className="lotacao-barra" style={{ width: `${pct}%` }} />
      <span className="lotacao-marco" style={{ left: `${marco}%` }} />
    </span>
  )
}
