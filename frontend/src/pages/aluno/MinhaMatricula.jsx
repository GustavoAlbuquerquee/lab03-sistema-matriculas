import { useCallback, useEffect, useState } from 'react'
import { api } from '../../api'
import { Alert, Badge, Confirm, Empty, Loading, PageHeader, Stat } from '../../components/ui'
import {
  STATUS_DISCIPLINA,
  STATUS_MATRICULA,
  TIPO_MATRICULA,
  descreverDisciplina,
  formatData,
  formatDataHora,
  formatMoeda,
} from '../../util'

function situacaoInscricao(inscricao, ativas) {
  if (inscricao.confirmada) return { texto: 'Confirmada', detalhe: 'cobrança enviada' }
  if (inscricao.cobranca) return { texto: 'Alterada', detalhe: 'confirme novamente' }
  if (ativas > 0) return { texto: 'Pendente', detalhe: 'aguardando confirmação' }
  return { texto: 'Sem matrículas', detalhe: 'escolha suas disciplinas' }
}

export default function MinhaMatricula() {
  const [inscricao, setInscricao] = useState(null)
  const [ofertadas, setOfertadas] = useState([])
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')
  const [processando, setProcessando] = useState('')
  const [cancelando, setCancelando] = useState(null)
  const [confirmando, setConfirmando] = useState(false)

  const carregar = useCallback(async () => {
    try {
      const [i, o] = await Promise.all([api.get('/api/inscricao'), api.get('/api/disciplinas/ofertadas')])
      setInscricao(i)
      setOfertadas(o)
    } catch (err) {
      setErro(err.message)
    }
  }, [])

  useEffect(() => {
    carregar()
  }, [carregar])

  const avisar = (tipo, mensagem) => {
    setErro(tipo === 'erro' ? mensagem : '')
    setSucesso(tipo === 'sucesso' ? mensagem : '')
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  const matricular = async (disciplina, tipo) => {
    setProcessando(`${disciplina.id}-${tipo}`)
    try {
      await api.post('/api/matriculas', { disciplinaId: disciplina.id, tipo })
      avisar('sucesso', `Matrícula em ${descreverDisciplina(disciplina)} realizada como ${TIPO_MATRICULA[tipo].toLowerCase()}.`)
      await carregar()
    } catch (err) {
      avisar('erro', err.message)
    } finally {
      setProcessando('')
    }
  }

  const cancelar = async () => {
    await api.patch(`/api/matriculas/${cancelando.id}/cancelar`)
    avisar('sucesso', `Matrícula em ${descreverDisciplina(cancelando.disciplina)} cancelada.`)
    setCancelando(null)
    await carregar()
  }

  const confirmar = async () => {
    const cobranca = await api.post('/api/inscricao/confirmar')
    setConfirmando(false)
    avisar(
      'sucesso',
      `Inscrição confirmada. O sistema de cobranças foi notificado: ${cobranca.totalCreditos} créditos, total de ${formatMoeda(cobranca.valorTotal)}.`,
    )
    await carregar()
  }

  if (inscricao === null) {
    return erro ? <Alert>{erro}</Alert> : <Loading />
  }

  const { periodo } = inscricao
  if (!periodo) {
    return (
      <section>
        <PageHeader titulo="Minha matrícula" />
        <Empty titulo="Nenhum período de matrícula foi aberto">Aguarde a secretaria abrir o período do próximo semestre.</Empty>
      </section>
    )
  }

  const ativas = inscricao.matriculas.filter((m) => m.status === 'ATIVA')
  const matriculadas = new Set(ativas.map((m) => m.disciplina?.id))
  const situacao = situacaoInscricao(inscricao, ativas.length)
  const aberto = periodo.aberto

  return (
    <section>
      <PageHeader
        titulo={`Matrícula ${periodo.semestre}`}
        descricao={`Período de ${formatData(periodo.dataInicio)} a ${formatData(periodo.dataFim)}. Escolha até ${inscricao.limiteObrigatorias} disciplinas obrigatórias (1ª opção) e ${inscricao.limiteOptativas} optativas (alternativas).`}
      />
      <Alert onClose={() => setErro('')}>{erro}</Alert>
      <Alert tipo="sucesso" onClose={() => setSucesso('')}>{sucesso}</Alert>
      {!aberto && (
        <Alert tipo="info">
          O período de matrícula de {periodo.semestre} foi encerrado em {formatDataHora(periodo.dataEncerramento)}. Não é mais
          possível matricular ou cancelar.
        </Alert>
      )}

      <div className="stats">
        <Stat rotulo="Período" valor={aberto ? 'Aberto' : 'Encerrado'} detalhe={`até ${formatData(periodo.dataFim)}`} />
        <Stat rotulo="Obrigatórias" valor={`${inscricao.obrigatorias}/${inscricao.limiteObrigatorias}`} />
        <Stat rotulo="Optativas" valor={`${inscricao.optativas}/${inscricao.limiteOptativas}`} />
        <Stat rotulo="Inscrição" valor={situacao.texto} detalhe={situacao.detalhe} destaque={inscricao.confirmada} />
      </div>

      {aberto && ativas.length > 0 && !inscricao.confirmada && (
        <div className="card destaque">
          <div className="card-head">
            <div>
              <h2>{inscricao.cobranca ? 'Suas matrículas mudaram' : 'Confirme sua inscrição'}</h2>
              <p className="muted">
                {inscricao.cobranca
                  ? 'Você alterou suas matrículas depois da última confirmação. Confirme novamente para atualizar a cobrança do semestre.'
                  : 'Ao confirmar, o sistema de cobranças é notificado para cobrar as disciplinas deste semestre.'}
              </p>
            </div>
            <button type="button" className="btn btn-primary" onClick={() => setConfirmando(true)}>
              Confirmar inscrição
            </button>
          </div>
        </div>
      )}

      <h2 className="section-title">Minhas matrículas no semestre</h2>
      {inscricao.matriculas.length === 0 ? (
        <Empty titulo="Você ainda não se matriculou">Escolha as disciplinas na lista de ofertadas abaixo.</Empty>
      ) : (
        <div className="table-wrap card card-flush">
          <table className="table">
            <thead>
              <tr>
                <th>Disciplina</th>
                <th>Professor</th>
                <th>Tipo</th>
                <th>Situação</th>
                <th>Data</th>
                <th className="acoes">Ações</th>
              </tr>
            </thead>
            <tbody>
              {inscricao.matriculas.map((m) => (
                <tr key={m.id} className={m.status !== 'ATIVA' ? 'linha-inativa' : undefined}>
                  <td>
                    {descreverDisciplina(m.disciplina)}
                    <span className="sub">
                      {m.disciplina?.creditos} créditos · <Badge status={m.disciplina?.status} rotulos={STATUS_DISCIPLINA} />
                    </span>
                  </td>
                  <td>{m.disciplina?.professor?.nome}</td>
                  <td>{TIPO_MATRICULA[m.tipo]}</td>
                  <td>
                    <Badge status={m.status} rotulos={STATUS_MATRICULA} />
                  </td>
                  <td>{formatDataHora(m.dataCancelamento || m.dataMatricula)}</td>
                  <td className="acoes">
                    {m.status === 'ATIVA' && aberto && (
                      <button type="button" className="btn btn-ghost btn-sm texto-perigo" onClick={() => setCancelando(m)}>
                        Cancelar
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {inscricao.cobranca && (
        <div className="card">
          <div className="card-head">
            <div>
              <span className="eyebrow">Sistema de cobranças</span>
              <h2>Cobrança do semestre {inscricao.cobranca.semestre}</h2>
              <p className="muted">Gerada em {formatDataHora(inscricao.cobranca.dataGeracao)}</p>
            </div>
            <div className="valor-total">
              <span className="muted small">{inscricao.cobranca.totalCreditos} créditos</span>
              <strong>{formatMoeda(inscricao.cobranca.valorTotal)}</strong>
            </div>
          </div>
          <ul className="lista">
            {inscricao.cobranca.itens.map((i) => (
              <li key={i.disciplinaId}>
                {i.codigo} · {i.nome} <span className="muted">({i.creditos} créditos, {formatMoeda(i.valor)})</span>
              </li>
            ))}
          </ul>
        </div>
      )}

      <h2 className="section-title">Disciplinas ofertadas em {periodo.semestre}</h2>
      {ofertadas.length === 0 ? (
        <Empty titulo="Nenhuma disciplina ofertada para o seu curso neste semestre" />
      ) : (
        <div className="table-wrap card card-flush">
          <table className="table">
            <thead>
              <tr>
                <th>Código</th>
                <th>Disciplina</th>
                <th>Professor</th>
                <th className="num">Créditos</th>
                <th className="num">Vagas</th>
                <th>Status</th>
                <th className="acoes">Matricular como</th>
              </tr>
            </thead>
            <tbody>
              {ofertadas.map((d) => (
                <tr key={d.id}>
                  <td className="mono">{d.codigo}</td>
                  <td>{d.nome}</td>
                  <td>{d.professor?.nome}</td>
                  <td className="num">{d.creditos}</td>
                  <td className="num">
                    {d.vagasDisponiveis} de {d.vagas}
                  </td>
                  <td>
                    <Badge status={d.status} rotulos={STATUS_DISCIPLINA} />
                  </td>
                  <td className="acoes">
                    {matriculadas.has(d.id) ? (
                      <span className="badge badge-ok">Matriculado</span>
                    ) : aberto ? (
                      <>
                        <button
                          type="button"
                          className="btn btn-primary btn-sm"
                          disabled={Boolean(processando)}
                          onClick={() => matricular(d, 'OBRIGATORIA')}
                        >
                          {processando === `${d.id}-OBRIGATORIA` ? '...' : 'Obrigatória'}
                        </button>
                        <button
                          type="button"
                          className="btn btn-ghost btn-sm"
                          disabled={Boolean(processando)}
                          onClick={() => matricular(d, 'OPTATIVA')}
                        >
                          {processando === `${d.id}-OPTATIVA` ? '...' : 'Optativa'}
                        </button>
                      </>
                    ) : (
                      <span className="muted small">Período encerrado</span>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {cancelando && (
        <Confirm
          titulo="Cancelar matrícula"
          mensagem={`Deseja cancelar sua matrícula em ${descreverDisciplina(cancelando.disciplina)}? A vaga será liberada para outros alunos.`}
          confirmarLabel="Cancelar matrícula"
          perigo
          onConfirm={cancelar}
          onClose={() => setCancelando(null)}
        />
      )}
      {confirmando && (
        <Confirm
          titulo={`Confirmar inscrição em ${periodo.semestre}`}
          mensagem={
            <>
              <p>
                Você está matriculado em <b>{ativas.length}</b> disciplina(s): {inscricao.obrigatorias} obrigatória(s) e{' '}
                {inscricao.optativas} optativa(s).
              </p>
              <p>O sistema de cobranças será notificado para cobrar essas disciplinas no semestre.</p>
            </>
          }
          confirmarLabel="Confirmar e notificar cobranças"
          onConfirm={confirmar}
          onClose={() => setConfirmando(false)}
        />
      )}
    </section>
  )
}
