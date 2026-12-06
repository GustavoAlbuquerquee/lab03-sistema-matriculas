import { useCallback, useEffect, useState } from 'react'
import { api } from '../../api'
import { IconeMais } from '../../components/icones'
import { Alert, Confirm, Empty, Field, Loading, Modal, PageHeader } from '../../components/ui'

function ProfessorForm({ inicial, onSalvo, onClose }) {
  const [form, setForm] = useState({ nome: inicial?.nome || '', login: inicial?.login || '', senha: '' })
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  const set = (campo) => (e) => setForm({ ...form, [campo]: e.target.value })

  const salvar = async (e) => {
    e.preventDefault()
    setErro('')
    setEnviando(true)
    try {
      const salvo = inicial ? await api.put(`/api/professores/${inicial.id}`, form) : await api.post('/api/professores', form)
      onSalvo(salvo, Boolean(inicial))
    } catch (err) {
      setErro(err.message)
      setEnviando(false)
    }
  }

  return (
    <Modal titulo={inicial ? 'Editar professor' : 'Novo professor'} onClose={onClose}>
      <Alert onClose={() => setErro('')}>{erro}</Alert>
      <form className="form" onSubmit={salvar}>
        <Field label="Nome">
          <input value={form.nome} onChange={set('nome')} required autoComplete="off" />
        </Field>
        <Field label="Login">
          <input className="mono" value={form.login} onChange={set('login')} required autoComplete="off" spellCheck={false} autoCapitalize="none" />
        </Field>
        <Field label="Senha" hint={inicial ? 'Deixe em branco para manter a senha atual' : 'Mínimo de 6 caracteres'}>
          <input type="password" value={form.senha} onChange={set('senha')} required={!inicial} autoComplete="new-password" />
        </Field>
        <div className="form-actions">
          <button type="button" className="btn btn-ghost" onClick={onClose}>
            Cancelar
          </button>
          <button type="submit" className={`btn btn-primary${enviando ? ' is-busy' : ''}`} disabled={enviando}>
            {enviando ? 'Salvando...' : 'Salvar'}
          </button>
        </div>
      </form>
    </Modal>
  )
}

export default function Professores() {
  const [professores, setProfessores] = useState(null)
  const [disciplinas, setDisciplinas] = useState([])
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')
  const [editando, setEditando] = useState(undefined)
  const [excluindo, setExcluindo] = useState(null)

  const carregar = useCallback(async () => {
    try {
      const [p, d] = await Promise.all([api.get('/api/professores'), api.get('/api/disciplinas')])
      setProfessores(p)
      setDisciplinas(d)
    } catch (err) {
      setErro(err.message)
      setProfessores([])
    }
  }, [])

  useEffect(() => {
    carregar()
  }, [carregar])

  if (professores === null) return <Loading />

  const salvo = async (p, edicao) => {
    setEditando(undefined)
    setSucesso(`Professor ${p.nome} ${edicao ? 'atualizado' : 'cadastrado'} com sucesso.`)
    await carregar()
  }

  const excluir = async () => {
    await api.del(`/api/professores/${excluindo.id}`)
    setSucesso(`Professor ${excluindo.nome} excluído.`)
    setExcluindo(null)
    await carregar()
  }

  return (
    <section>
      <PageHeader titulo="Professores" descricao="Professores acessam o sistema para ver os alunos matriculados em suas disciplinas.">
        <button type="button" className="btn btn-primary" onClick={() => setEditando(null)}>
          <IconeMais tamanho={18} />
          Novo professor
        </button>
      </PageHeader>
      <Alert onClose={() => setErro('')}>{erro}</Alert>
      <Alert tipo="sucesso" onClose={() => setSucesso('')}>{sucesso}</Alert>

      {professores.length === 0 ? (
        <Empty titulo="Nenhum professor cadastrado" />
      ) : (
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>Nome</th>
                <th>Login</th>
                <th>Disciplinas</th>
                <th className="acoes">Ações</th>
              </tr>
            </thead>
            <tbody>
              {professores.map((p) => {
                const suas = disciplinas.filter((d) => d.professor?.id === p.id)
                return (
                  <tr key={p.id}>
                    <td className="cel-titulo">
                      <span className="titulo-linha">{p.nome}</span>
                    </td>
                    <td data-label="Login" className="mono">
                      {p.login}
                    </td>
                    <td data-label="Disciplinas" className="mono">
                      {suas.length ? suas.map((d) => d.codigo).join(', ') : <span className="muted">Nenhuma</span>}
                    </td>
                    <td className="acoes">
                      <button type="button" className="btn btn-ghost btn-sm" onClick={() => setEditando(p)}>
                        Editar
                      </button>
                      <button type="button" className="btn btn-ghost btn-sm texto-perigo" onClick={() => setExcluindo(p)}>
                        Excluir
                      </button>
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      )}

      {editando !== undefined && <ProfessorForm inicial={editando} onSalvo={salvo} onClose={() => setEditando(undefined)} />}
      {excluindo && (
        <Confirm
          titulo="Excluir professor"
          mensagem={`Deseja excluir ${excluindo.nome}?`}
          confirmarLabel="Excluir"
          perigo
          onConfirm={excluir}
          onClose={() => setExcluindo(null)}
        />
      )}
    </section>
  )
}
