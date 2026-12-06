import { useEffect, useState } from 'react'
import { api } from '../../api'
import { Alert, Badge, Empty, Loading, PageHeader } from '../../components/ui'
import { STATUS_DISCIPLINA, STATUS_MATRICULA, TIPO_MATRICULA, descreverDisciplina, formatDataHora } from '../../util'

export default function Historico() {
  const [matriculas, setMatriculas] = useState(null)
  const [erro, setErro] = useState('')

  useEffect(() => {
    api
      .get('/api/matriculas')
      .then(setMatriculas)
      .catch((err) => {
        setErro(err.message)
        setMatriculas([])
      })
  }, [])

  if (matriculas === null) return <Loading />

  const semestres = [...new Set(matriculas.map((m) => m.semestre))].sort().reverse()

  return (
    <section>
      <PageHeader titulo="Histórico de matrículas" descricao="Todas as suas matrículas, inclusive as canceladas." />
      <Alert>{erro}</Alert>
      {matriculas.length === 0 && <Empty titulo="Nenhuma matrícula registrada" />}
      {semestres.map((s) => (
        <div key={s}>
          <h2 className="section-title">Semestre {s}</h2>
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Disciplina</th>
                  <th>Tipo</th>
                  <th>Matrícula</th>
                  <th>Disciplina no semestre</th>
                  <th>Feita em</th>
                  <th>Cancelada em</th>
                </tr>
              </thead>
              <tbody>
                {matriculas
                  .filter((m) => m.semestre === s)
                  .map((m) => (
                    <tr key={m.id} className={m.status !== 'ATIVA' ? 'linha-inativa' : undefined}>
                      <td className="cel-titulo">
                        <span className="titulo-linha">{descreverDisciplina(m.disciplina)}</span>
                      </td>
                      <td data-label="Tipo">{TIPO_MATRICULA[m.tipo]}</td>
                      <td data-label="Matrícula">
                        <Badge status={m.status} rotulos={STATUS_MATRICULA} />
                      </td>
                      <td data-label="Disciplina no semestre">
                        <Badge status={m.disciplina?.status} rotulos={STATUS_DISCIPLINA} />
                      </td>
                      <td data-label="Feita em" className="data">
                        {formatDataHora(m.dataMatricula)}
                      </td>
                      <td data-label="Cancelada em" className="data">
                        {formatDataHora(m.dataCancelamento)}
                      </td>
                    </tr>
                  ))}
              </tbody>
            </table>
          </div>
        </div>
      ))}
    </section>
  )
}
