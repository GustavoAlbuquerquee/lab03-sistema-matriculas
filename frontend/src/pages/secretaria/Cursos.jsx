import { useCallback, useEffect, useState } from 'react'
import { api } from '../../api'
import { Alert, Badge, Confirm, Empty, Field, Loading, Modal, PageHeader } from '../../components/ui'
import { STATUS_DISCIPLINA } from '../../util'

function CursoForm({ inicial, onSalvo, onClose }) {
  const [form, setForm] = useState({ nome: inicial?.nome || '', creditos: inicial?.creditos || 240 })
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  const salvar = async (e) => {
    e.preventDefault()
    setErro('')
    setEnviando(true)
    const corpo = { nome: form.nome, creditos: Number(form.creditos) }
    try {
      const salvo = inicial ? await api.put(`/api/cursos/${inicial.id}`, corpo) : await api.post('/api/cursos', corpo)
      onSalvo(salvo, Boolean(inicial))
    } catch (err) {
      setErro(err.message)
      setEnviando(false)
    }
  }

  return (
    <Modal titulo={inicial ? 'Editar curso' : 'Novo curso'} onClose={onClose}>
      <Alert onClose={() => setErro('')}>{erro}</Alert>
      <form className="form" onSubmit={salvar}>
        <Field label="Nome">
          <input value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} required />
        </Field>
        <Field label="Número de créditos">
          <input type="number" min="1" value={form.creditos} onChange={(e) => setForm({ ...form, creditos: e.target.value })} required />
        </Field>
        <div className="form-actions">
          <button type="button" className="btn btn-ghost" onClick={onClose}>
            Cancelar
          </button>
          <button type="submit" className="btn btn-primary" disabled={enviando}>
            {enviando ? 'Salvando...' : 'Salvar'}
          </button>
        </div>
      </form>
    </Modal>
  )
}

export default function Cursos() {
  const [cursos, setCursos] = useState(null)
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')
  const [editando, setEditando] = useState(undefined)
  const [excluindo, setExcluindo] = useState(null)
  const [aberto, setAberto] = useState(null)

  const carregar = useCallback(async () => {
    try {
      setCursos(await api.get('/api/cursos'))
    } catch (err) {
      setErro(err.message)
      setCursos([])
    }
  }, [])

  useEffect(() => {
    carregar()
  }, [carregar])

  if (cursos === null) return <Loading />

  const salvo = async (c, edicao) => {
    setEditando(undefined)
    setSucesso(`Curso ${c.nome} ${edicao ? 'atualizado' : 'cadastrado'} com sucesso.`)
    await carregar()
  }

  const excluir = async () => {
    await api.del(`/api/cursos/${excluindo.id}`)
    setSucesso(`Curso ${excluindo.nome} excluído.`)
    setExcluindo(null)
    await carregar()
  }

  return (
    <section>
      <PageHeader titulo="Cursos" descricao="Cada curso tem nome, número de créditos e é constituído por várias disciplinas.">
        <button type="button" className="btn btn-primary" onClick={() => setEditando(null)}>
          Novo curso
        </button>
      </PageHeader>
      <Alert onClose={() => setErro('')}>{erro}</Alert>
      <Alert tipo="sucesso" onClose={() => setSucesso('')}>{sucesso}</Alert>

      {cursos.length === 0 ? (
        <Empty titulo="Nenhum curso cadastrado" />
      ) : (
        <div className="lista-cards">
          {cursos.map((c) => (
            <article key={c.id} className="card">
              <div className="card-head">
                <div>
                  <h2>{c.nome}</h2>
                  <p className="muted">
                    {c.creditos} créditos · {c.disciplinas.length} disciplina(s)
                  </p>
                </div>
                <div className="page-actions">
                  <button type="button" className="btn btn-ghost btn-sm" onClick={() => setAberto(aberto === c.id ? null : c.id)}>
                    {aberto === c.id ? 'Ocultar disciplinas' : 'Ver disciplinas'}
                  </button>
                  <button type="button" className="btn btn-ghost btn-sm" onClick={() => setEditando(c)}>
                    Editar
                  </button>
                  <button type="button" className="btn btn-ghost btn-sm texto-perigo" onClick={() => setExcluindo(c)}>
                    Excluir
                  </button>
                </div>
              </div>
              {aberto === c.id &&
                (c.disciplinas.length === 0 ? (
                  <p className="muted">Nenhuma disciplina cadastrada para este curso.</p>
                ) : (
                  <div className="table-wrap">
                    <table className="table">
                      <thead>
                        <tr>
                          <th>Código</th>
                          <th>Disciplina</th>
                          <th>Semestre</th>
                          <th className="num">Créditos</th>
                          <th>Status</th>
                        </tr>
                      </thead>
                      <tbody>
                        {c.disciplinas.map((d) => (
                          <tr key={d.id}>
                            <td className="mono">{d.codigo}</td>
                            <td>{d.nome}</td>
                            <td className="mono">{d.semestre}</td>
                            <td className="num">{d.creditos}</td>
                            <td>
                              <Badge status={d.status} rotulos={STATUS_DISCIPLINA} />
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                ))}
            </article>
          ))}
        </div>
      )}

      {editando !== undefined && <CursoForm inicial={editando} onSalvo={salvo} onClose={() => setEditando(undefined)} />}
      {excluindo && (
        <Confirm
          titulo="Excluir curso"
          mensagem={`Deseja excluir o curso ${excluindo.nome}?`}
          confirmarLabel="Excluir"
          perigo
          onConfirm={excluir}
          onClose={() => setExcluindo(null)}
        />
      )}
    </section>
  )
}
