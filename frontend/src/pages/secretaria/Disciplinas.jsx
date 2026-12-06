import { useCallback, useEffect, useMemo, useState } from 'react'
import { api } from '../../api'
import AlunosDaDisciplina from '../../components/AlunosDaDisciplina'
import { IconeMais } from '../../components/icones'
import { Alert, Badge, Confirm, Empty, Field, Loading, Modal, PageHeader } from '../../components/ui'
import { STATUS_DISCIPLINA, descreverDisciplina } from '../../util'

const VAZIA = { codigo: '', nome: '', creditos: 4, cursoId: '', professorId: '', semestre: '', vagas: 60 }

function DisciplinaForm({ inicial, cursos, professores, semestrePadrao, onSalvo, onClose }) {
  const [form, setForm] = useState(() =>
    inicial
      ? {
          codigo: inicial.codigo,
          nome: inicial.nome,
          creditos: inicial.creditos,
          cursoId: inicial.curso?.id || '',
          professorId: inicial.professor?.id || '',
          semestre: inicial.semestre,
          vagas: inicial.vagas,
        }
      : { ...VAZIA, semestre: semestrePadrao, cursoId: cursos[0]?.id || '', professorId: professores[0]?.id || '' },
  )
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  const set = (campo) => (e) => setForm({ ...form, [campo]: e.target.value })

  const salvar = async (e) => {
    e.preventDefault()
    setErro('')
    setEnviando(true)
    const corpo = { ...form, creditos: Number(form.creditos), vagas: Number(form.vagas) }
    try {
      const salva = inicial
        ? await api.put(`/api/disciplinas/${inicial.id}`, corpo)
        : await api.post('/api/disciplinas', corpo)
      onSalvo(salva, Boolean(inicial))
    } catch (err) {
      setErro(err.message)
      setEnviando(false)
    }
  }

  return (
    <Modal titulo={inicial ? `Editar ${inicial.codigo}` : 'Nova disciplina'} onClose={onClose} largo>
      <Alert onClose={() => setErro('')}>{erro}</Alert>
      <form className="form form-grid" onSubmit={salvar}>
        <Field label="Código">
          <input
            className="mono"
            value={form.codigo}
            onChange={set('codigo')}
            required
            placeholder="ES110"
            autoComplete="off"
            spellCheck={false}
          />
        </Field>
        <Field label="Nome">
          <input value={form.nome} onChange={set('nome')} required autoComplete="off" />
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
        <Field label="Professor">
          <select value={form.professorId} onChange={set('professorId')} required>
            <option value="">Selecione</option>
            {professores.map((p) => (
              <option key={p.id} value={p.id}>
                {p.nome}
              </option>
            ))}
          </select>
        </Field>
        <Field label="Semestre" hint="Formato AAAA/1 ou AAAA/2">
          <input className="mono" value={form.semestre} onChange={set('semestre')} required autoComplete="off" />
        </Field>
        <Field label="Créditos">
          <input type="number" min="1" value={form.creditos} onChange={set('creditos')} required />
        </Field>
        <Field label="Vagas" hint="Entre 3 e 60 alunos">
          <input type="number" min="3" max="60" value={form.vagas} onChange={set('vagas')} required />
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

export default function Disciplinas() {
  const [disciplinas, setDisciplinas] = useState(null)
  const [cursos, setCursos] = useState([])
  const [professores, setProfessores] = useState([])
  const [periodo, setPeriodo] = useState(null)
  const [filtro, setFiltro] = useState('')
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')
  const [editando, setEditando] = useState(undefined)
  const [excluindo, setExcluindo] = useState(null)
  const [vendoAlunos, setVendoAlunos] = useState(null)

  const carregar = useCallback(async () => {
    try {
      const [d, c, p, atual] = await Promise.all([
        api.get('/api/disciplinas'),
        api.get('/api/cursos'),
        api.get('/api/professores'),
        api.get('/api/periodos/atual'),
      ])
      setDisciplinas(d)
      setCursos(c)
      setProfessores(p)
      setPeriodo(atual)
      setFiltro((f) => f || atual?.semestre || '')
    } catch (err) {
      setErro(err.message)
      setDisciplinas([])
    }
  }, [])

  useEffect(() => {
    carregar()
  }, [carregar])

  const semestres = useMemo(
    () => [...new Set((disciplinas || []).map((d) => d.semestre))].sort().reverse(),
    [disciplinas],
  )

  if (disciplinas === null) return <Loading />

  const visiveis = filtro ? disciplinas.filter((d) => d.semestre === filtro) : disciplinas

  const salvo = async (d, edicao) => {
    setEditando(undefined)
    setSucesso(`Disciplina ${d.codigo} ${edicao ? 'atualizada' : 'cadastrada'} com sucesso.`)
    await carregar()
  }

  const excluir = async () => {
    await api.del(`/api/disciplinas/${excluindo.id}`)
    setSucesso(`Disciplina ${excluindo.codigo} excluída.`)
    setExcluindo(null)
    await carregar()
  }

  return (
    <section>
      <PageHeader titulo="Disciplinas" descricao="Currículo ofertado em cada semestre, com professor responsável e vagas.">
        <select className="filtro" value={filtro} onChange={(e) => setFiltro(e.target.value)} aria-label="Filtrar por semestre">
          <option value="">Todos os semestres</option>
          {semestres.map((s) => (
            <option key={s} value={s}>
              {s}
            </option>
          ))}
        </select>
        <button
          type="button"
          className="btn btn-primary"
          onClick={() => setEditando(null)}
          disabled={cursos.length === 0 || professores.length === 0}
        >
          <IconeMais tamanho={18} />
          Nova disciplina
        </button>
      </PageHeader>
      <Alert onClose={() => setErro('')}>{erro}</Alert>
      <Alert tipo="sucesso" onClose={() => setSucesso('')}>{sucesso}</Alert>

      {visiveis.length === 0 ? (
        <Empty titulo="Nenhuma disciplina neste filtro">Cadastre as disciplinas que serão ofertadas no semestre.</Empty>
      ) : (
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>Código</th>
                <th>Disciplina</th>
                <th>Professor</th>
                <th>Semestre</th>
                <th className="num">Créditos</th>
                <th className="num">Inscritos</th>
                <th>Status</th>
                <th className="acoes">Ações</th>
              </tr>
            </thead>
            <tbody>
              {visiveis.map((d) => (
                <tr key={d.id} className={d.status === 'CANCELADA' ? 'linha-inativa' : undefined}>
                  <td className="mono cel-codigo">{d.codigo}</td>
                  <td className="cel-titulo">
                    <span className="titulo-linha">{d.nome}</span>
                    <span className="sub">{d.curso?.nome}</span>
                  </td>
                  <td data-label="Professor">{d.professor?.nome || '-'}</td>
                  <td data-label="Semestre" className="mono">
                    {d.semestre}
                  </td>
                  <td data-label="Créditos" className="num">
                    {d.creditos}
                  </td>
                  <td data-label="Inscritos" className="num">
                    {d.inscritos}/{d.vagas}
                  </td>
                  <td data-label="Status">
                    <Badge status={d.status} rotulos={STATUS_DISCIPLINA} />
                  </td>
                  <td className="acoes">
                    <button type="button" className="btn btn-ghost btn-sm" onClick={() => setVendoAlunos(d)}>
                      Alunos
                    </button>
                    <button type="button" className="btn btn-ghost btn-sm" onClick={() => setEditando(d)}>
                      Editar
                    </button>
                    <button type="button" className="btn btn-ghost btn-sm texto-perigo" onClick={() => setExcluindo(d)}>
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
        <DisciplinaForm
          inicial={editando}
          cursos={cursos}
          professores={professores}
          semestrePadrao={periodo?.aberto ? periodo.semestre : ''}
          onSalvo={salvo}
          onClose={() => setEditando(undefined)}
        />
      )}
      {excluindo && (
        <Confirm
          titulo="Excluir disciplina"
          mensagem={`Deseja excluir ${descreverDisciplina(excluindo)} (${excluindo.semestre})?`}
          confirmarLabel="Excluir"
          perigo
          onConfirm={excluir}
          onClose={() => setExcluindo(null)}
        />
      )}
      {vendoAlunos && (
        <Modal titulo={`Alunos de ${descreverDisciplina(vendoAlunos)}`} onClose={() => setVendoAlunos(null)} largo>
          <AlunosDaDisciplina disciplina={vendoAlunos} />
        </Modal>
      )}
    </section>
  )
}
