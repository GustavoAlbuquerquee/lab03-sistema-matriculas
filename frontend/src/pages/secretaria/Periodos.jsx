import { useCallback, useEffect, useState } from 'react'
import { api } from '../../api'
import { Alert, Confirm, Empty, Field, Loading, PageHeader, Stat } from '../../components/ui'
import { descreverDisciplina, formatData, formatDataHora, hoje } from '../../util'

function proximoSemestre() {
  const d = new Date()
  return d.getMonth() < 6 ? `${d.getFullYear()}/2` : `${d.getFullYear() + 1}/1`
}

function semestreSeguinte(semestre) {
  const [ano, numero] = semestre.split('/')
  return numero === '1' ? `${ano}/2` : `${Number(ano) + 1}/1`
}

export default function Periodos() {
  const [periodos, setPeriodos] = useState(null)
  const [disciplinas, setDisciplinas] = useState([])
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')
  const [form, setForm] = useState({ semestre: proximoSemestre(), dataInicio: hoje(), dataFim: '' })
  const [enviando, setEnviando] = useState(false)
  const [encerrando, setEncerrando] = useState(null)
  const [resultado, setResultado] = useState(null)

  const carregar = useCallback(async () => {
    try {
      const [p, d] = await Promise.all([api.get('/api/periodos'), api.get('/api/disciplinas')])
      setPeriodos(p)
      setDisciplinas(d)
      if (p.length > 0) {
        setForm((f) => ({ ...f, semestre: semestreSeguinte(p[0].semestre) }))
      }
    } catch (err) {
      setErro(err.message)
      setPeriodos([])
    }
  }, [])

  useEffect(() => {
    carregar()
  }, [carregar])

  const abrir = async (e) => {
    e.preventDefault()
    setErro('')
    setSucesso('')
    setResultado(null)
    setEnviando(true)
    try {
      const periodo = await api.post('/api/periodos', form)
      setSucesso(`Período de matrícula de ${periodo.semestre} aberto até ${formatData(periodo.dataFim)}.`)
      await carregar()
    } catch (err) {
      setErro(err.message)
    } finally {
      setEnviando(false)
    }
  }

  const encerrar = async () => {
    const r = await api.patch(`/api/periodos/${encerrando.id}/encerrar`)
    setEncerrando(null)
    setSucesso('')
    setResultado(r)
    await carregar()
  }

  if (periodos === null) return <Loading />

  const aberto = periodos.find((p) => p.aberto)
  const doSemestre = aberto ? disciplinas.filter((d) => d.semestre === aberto.semestre) : []
  const vaoAtivar = doSemestre.filter((d) => d.inscritos >= 3)
  const vaoCancelar = doSemestre.filter((d) => d.inscritos < 3)
  const totalInscricoes = doSemestre.reduce((soma, d) => soma + d.inscritos, 0)

  return (
    <section>
      <PageHeader
        titulo="Período de matrícula"
        descricao="Abra o período para os alunos se matricularem. Ao encerrar, disciplinas com menos de 3 alunos são canceladas e as demais passam a ser ativas no semestre."
      />
      <Alert onClose={() => setErro('')}>{erro}</Alert>
      <Alert tipo="sucesso" onClose={() => setSucesso('')}>{sucesso}</Alert>

      {resultado && (
        <div className="painel resultado">
          <h2>Período {resultado.periodo.semestre} encerrado</h2>
          <div className="stats">
            <Stat rotulo="Disciplinas ativas" valor={resultado.disciplinasAtivas.length} destaque={resultado.disciplinasAtivas.length > 0} />
            <Stat
              rotulo="Disciplinas canceladas"
              valor={resultado.disciplinasCanceladas.length}
              tom={resultado.disciplinasCanceladas.length > 0 ? 'erro' : undefined}
            />
            <Stat rotulo="Matrículas canceladas" valor={resultado.matriculasCanceladas} detalhe="por disciplina cancelada" />
            <Stat rotulo="Cobranças atualizadas" valor={resultado.cobrancasAtualizadas} />
          </div>
          <div className="duas-colunas">
            <div className="bloco-resultado bloco-ativas">
              <h3>Ativas no semestre</h3>
              <ul className="lista">
                {resultado.disciplinasAtivas.map((d) => (
                  <li key={d.id}>
                    <span className="lista-item">{descreverDisciplina(d)}</span>{' '}
                    <span className="muted lista-valor">({d.inscritos} {d.inscritos === 1 ? 'aluno' : 'alunos'})</span>
                  </li>
                ))}
                {resultado.disciplinasAtivas.length === 0 && <li className="muted">Nenhuma</li>}
              </ul>
            </div>
            <div className="bloco-resultado bloco-canceladas">
              <h3>Canceladas (menos de 3 alunos)</h3>
              <ul className="lista">
                {resultado.disciplinasCanceladas.map((d) => (
                  <li key={d.id}>
                    <span className="lista-item">{descreverDisciplina(d)}</span>{' '}
                    <span className="muted lista-valor">({d.inscritos} {d.inscritos === 1 ? 'aluno' : 'alunos'})</span>
                  </li>
                ))}
                {resultado.disciplinasCanceladas.length === 0 && <li className="muted">Nenhuma</li>}
              </ul>
            </div>
          </div>
        </div>
      )}

      {aberto ? (
        <div className="painel periodo-aberto">
          <div className="painel-topo">
            <div>
              <div className="titulo-com-selo">
                <h2>Semestre {aberto.semestre}</h2>
                <span className="badge badge-ok">Período aberto</span>
              </div>
              <p className="muted">
                De {formatData(aberto.dataInicio)} a {formatData(aberto.dataFim)}
              </p>
            </div>
            <button type="button" className="btn btn-danger" onClick={() => setEncerrando(aberto)}>
              Encerrar período
            </button>
          </div>
          <div className="stats">
            <Stat rotulo="Disciplinas ofertadas" valor={doSemestre.length} />
            <Stat rotulo="Inscrições ativas" valor={totalInscricoes} />
            <Stat rotulo="Com 3 ou mais alunos" valor={vaoAtivar.length} detalhe="serão ativadas" destaque={vaoAtivar.length > 0} />
            <Stat
              rotulo="Com menos de 3 alunos"
              valor={vaoCancelar.length}
              detalhe="serão canceladas"
              tom={vaoCancelar.length > 0 ? 'erro' : undefined}
            />
          </div>
        </div>
      ) : (
        <form className="painel form form-grid" onSubmit={abrir}>
          <h2 className="field-full">Abrir novo período</h2>
          <Field label="Semestre" hint="Formato AAAA/1 ou AAAA/2">
            <input value={form.semestre} onChange={(e) => setForm({ ...form, semestre: e.target.value })} required />
          </Field>
          <Field label="Início">
            <input type="date" value={form.dataInicio} onChange={(e) => setForm({ ...form, dataInicio: e.target.value })} required />
          </Field>
          <Field label="Término">
            <input type="date" value={form.dataFim} onChange={(e) => setForm({ ...form, dataFim: e.target.value })} required />
          </Field>
          <div className="form-actions field-full">
            <button type="submit" className={`btn btn-primary${enviando ? ' is-busy' : ''}`} disabled={enviando}>
              {enviando ? 'Abrindo...' : 'Abrir período'}
            </button>
          </div>
        </form>
      )}

      <h2 className="section-title">Histórico de períodos</h2>
      {periodos.length === 0 ? (
        <Empty titulo="Nenhum período cadastrado" />
      ) : (
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>Semestre</th>
                <th>Início</th>
                <th>Término</th>
                <th>Situação</th>
              </tr>
            </thead>
            <tbody>
              {periodos.map((p) => (
                <tr key={p.id}>
                  <td className="mono cel-titulo cel-semestre">{p.semestre}</td>
                  <td data-label="Início" className="data">
                    {formatData(p.dataInicio)}
                  </td>
                  <td data-label="Término" className="data">
                    {formatData(p.dataFim)}
                  </td>
                  <td data-label="Situação">
                    {p.aberto ? (
                      <span className="badge badge-ok">Aberto</span>
                    ) : (
                      <span className="badge badge-neutro">Encerrado em {formatDataHora(p.dataEncerramento)}</span>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {encerrando && (
        <Confirm
          titulo={`Encerrar o período de ${encerrando.semestre}?`}
          mensagem={
            <>
              <p>Depois de encerrado, os alunos não poderão mais se matricular nem cancelar matrículas neste semestre.</p>
              <p>
                <b>{vaoAtivar.length}</b> disciplina(s) com 3 ou mais alunos ficarão <b>ativas</b> e <b>{vaoCancelar.length}</b>{' '}
                serão <b>canceladas</b>. As cobranças dos alunos afetados serão atualizadas.
              </p>
            </>
          }
          confirmarLabel="Encerrar período"
          perigo
          onConfirm={encerrar}
          onClose={() => setEncerrando(null)}
        />
      )}
    </section>
  )
}
