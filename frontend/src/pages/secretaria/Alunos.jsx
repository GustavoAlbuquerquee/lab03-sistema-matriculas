import { useCallback, useEffect, useState } from 'react'
import { api } from '../../api'
import { IconeBusca, IconeMais } from '../../components/icones'
import { Alert, Confirm, Empty, Field, Loading, Modal, PageHeader } from '../../components/ui'

function AlunoForm({ inicial, cursos, onSalvo, onClose }) {
  const [form, setForm] = useState({
    nome: inicial?.nome || '',
    login: inicial?.login || '',
    senha: '',
    matricula: inicial?.matricula || '',
    cursoId: inicial?.curso?.id || cursos[0]?.id || '',
  })
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  const set = (campo) => (e) => setForm({ ...form, [campo]: e.target.value })

  const salvar = async (e) => {
    e.preventDefault()
    setErro('')
    setEnviando(true)
    try {
      const salvo = inicial ? await api.put(`/api/alunos/${inicial.id}`, form) : await api.post('/api/alunos', form)
      onSalvo(salvo, Boolean(inicial))
    } catch (err) {
      setErro(err.message)
      setEnviando(false)
    }
  }

  return (
    <Modal titulo={inicial ? 'Editar aluno' : 'Novo aluno'} onClose={onClose} largo>
      <Alert onClose={() => setErro('')}>{erro}</Alert>
      <form className="form form-grid" onSubmit={salvar}>
        <Field label="Nome" full>
          <input value={form.nome} onChange={set('nome')} required autoComplete="off" />
        </Field>
        <Field label="Número de matrícula">
          <input className="mono" value={form.matricula} onChange={set('matricula')} required autoComplete="off" inputMode="numeric" />
        </Field>
        <Field label="Curso">
          <select value={form.cursoId} onChange={set('cursoId')} required>
            <option value="">Selecione</option>
            {cursos.map((c) => (
              <option key={c.id} value={c.id}>
                {c.nome}
              </option>
            ))}
          </select>
        </Field>
        <Field label="Login">
          <input className="mono" value={form.login} onChange={set('login')} required autoComplete="off" spellCheck={false} autoCapitalize="none" />
        </Field>
        <Field label="Senha" hint={inicial ? 'Deixe em branco para manter a senha atual' : 'Mínimo de 6 caracteres'}>
          <input type="password" value={form.senha} onChange={set('senha')} required={!inicial} autoComplete="new-password" />
        </Field>
        <div className="form-actions field-full">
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

export default function Alunos() {
  const [alunos, setAlunos] = useState(null)
  const [cursos, setCursos] = useState([])
  const [busca, setBusca] = useState('')
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')
  const [editando, setEditando] = useState(undefined)
  const [excluindo, setExcluindo] = useState(null)

  const carregar = useCallback(async () => {
    try {
      const [a, c] = await Promise.all([api.get('/api/alunos'), api.get('/api/cursos')])
      setAlunos(a)
      setCursos(c)
    } catch (err) {
      setErro(err.message)
      setAlunos([])
    }
  }, [])

  useEffect(() => {
    carregar()
  }, [carregar])

  if (alunos === null) return <Loading />

  const termo = busca.trim().toLowerCase()
  const visiveis = termo
    ? alunos.filter((a) => `${a.nome} ${a.matricula} ${a.login}`.toLowerCase().includes(termo))
    : alunos

  const salvo = async (a, edicao) => {
    setEditando(undefined)
    setSucesso(`Aluno ${a.nome} ${edicao ? 'atualizado' : 'cadastrado'} com sucesso.`)
    await carregar()
  }

  const excluir = async () => {
    await api.del(`/api/alunos/${excluindo.id}`)
    setSucesso(`Aluno ${excluindo.nome} excluído.`)
    setExcluindo(null)
    await carregar()
  }

  return (
    <section>
      <PageHeader titulo="Alunos" descricao="Alunos cadastrados pela secretaria. Cada um acessa o sistema com o próprio login e senha.">
        <span className="busca">
          <IconeBusca tamanho={18} className="busca-icone" />
          <input
            type="search"
            placeholder="Buscar por nome, matrícula ou login"
            value={busca}
            onChange={(e) => setBusca(e.target.value)}
            aria-label="Buscar aluno"
            autoComplete="off"
            spellCheck={false}
          />
        </span>
        <button type="button" className="btn btn-primary" onClick={() => setEditando(null)} disabled={cursos.length === 0}>
          <IconeMais tamanho={18} />
          Novo aluno
        </button>
      </PageHeader>
      <Alert onClose={() => setErro('')}>{erro}</Alert>
      <Alert tipo="sucesso" onClose={() => setSucesso('')}>{sucesso}</Alert>

      {visiveis.length === 0 ? (
        <Empty titulo="Nenhum aluno encontrado" />
      ) : (
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>Nome</th>
                <th>Matrícula</th>
                <th>Login</th>
                <th>Curso</th>
                <th className="acoes">Ações</th>
              </tr>
            </thead>
            <tbody>
              {visiveis.map((a) => (
                <tr key={a.id}>
                  <td className="cel-titulo">
                    <span className="titulo-linha">{a.nome}</span>
                  </td>
                  <td data-label="Matrícula" className="mono">
                    {a.matricula}
                  </td>
                  <td data-label="Login" className="mono">
                    {a.login}
                  </td>
                  <td data-label="Curso">{a.curso?.nome || '-'}</td>
                  <td className="acoes">
                    <button type="button" className="btn btn-ghost btn-sm" onClick={() => setEditando(a)}>
                      Editar
                    </button>
                    <button type="button" className="btn btn-ghost btn-sm texto-perigo" onClick={() => setExcluindo(a)}>
                      Excluir
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {editando !== undefined && (
        <AlunoForm inicial={editando} cursos={cursos} onSalvo={salvo} onClose={() => setEditando(undefined)} />
      )}
      {excluindo && (
        <Confirm
          titulo="Excluir aluno"
          mensagem={`Deseja excluir ${excluindo.nome} (${excluindo.matricula})?`}
          confirmarLabel="Excluir"
          perigo
          onConfirm={excluir}
          onClose={() => setExcluindo(null)}
        />
      )}
    </section>
  )
}
