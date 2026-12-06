import { useEffect, useState } from 'react'
import { api } from '../../api'
import { Alert, Badge, Empty, Loading, PageHeader, Stat } from '../../components/ui'
import { STATUS_COBRANCA, formatDataHora, formatMoeda } from '../../util'

export default function Cobrancas() {
  const [cobrancas, setCobrancas] = useState(null)
  const [somenteVigentes, setSomenteVigentes] = useState(true)
  const [erro, setErro] = useState('')

  useEffect(() => {
    api
      .get('/api/cobrancas')
      .then(setCobrancas)
      .catch((err) => {
        setErro(err.message)
        setCobrancas([])
      })
  }, [])

  if (cobrancas === null) return <Loading />

  const vigentes = cobrancas.filter((c) => c.status === 'EMITIDA')
  const visiveis = somenteVigentes ? vigentes : cobrancas
  const total = vigentes.reduce((soma, c) => soma + Number(c.valorTotal || 0), 0)

  return (
    <section>
      <PageHeader
        titulo="Cobranças"
        descricao="Notificações enviadas ao sistema de cobranças quando o aluno confirma a inscrição no semestre."
      >
        <label className="check">
          <input type="checkbox" checked={somenteVigentes} onChange={(e) => setSomenteVigentes(e.target.checked)} />
          Somente vigentes
        </label>
      </PageHeader>
      <Alert>{erro}</Alert>

      <div className="stats">
        <Stat rotulo="Cobranças vigentes" valor={vigentes.length} />
        <Stat rotulo="Valor total vigente" valor={formatMoeda(total)} destaque />
        <Stat rotulo="Notificações enviadas" valor={cobrancas.length} detalhe="incluindo substituídas" />
      </div>

      {visiveis.length === 0 ? (
        <Empty titulo="Nenhuma cobrança gerada">As cobranças aparecem quando os alunos confirmam a inscrição.</Empty>
      ) : (
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>Aluno</th>
                <th>Semestre</th>
                <th>Disciplinas</th>
                <th className="num">Créditos</th>
                <th className="num">Valor</th>
                <th>Status</th>
                <th>Gerada em</th>
              </tr>
            </thead>
            <tbody>
              {visiveis.map((c) => (
                <tr key={c.id} className={c.status !== 'EMITIDA' ? 'linha-substituida' : undefined}>
                  <td className="cel-titulo">
                    <span className="titulo-linha">{c.aluno?.nome}</span>
                    <span className="sub mono">{c.aluno?.matricula}</span>
                  </td>
                  <td data-label="Semestre" className="mono">
                    {c.semestre}
                  </td>
                  <td data-label="Disciplinas" className="mono">
                    {c.itens.map((i) => i.codigo).join(', ')}
                  </td>
                  <td data-label="Créditos" className="num">
                    {c.totalCreditos}
                  </td>
                  <td data-label="Valor" className="num valor">
                    {formatMoeda(c.valorTotal)}
                  </td>
                  <td data-label="Status">
                    <Badge status={c.status} rotulos={STATUS_COBRANCA} />
                  </td>
                  <td data-label="Gerada em" className="data">
                    {formatDataHora(c.dataGeracao)}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}
