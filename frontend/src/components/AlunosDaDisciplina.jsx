import { useEffect, useState } from 'react'
import { api } from '../api'
import { STATUS_MATRICULA, TIPO_MATRICULA, formatDataHora } from '../util'
import { Alert, Badge, Empty, Loading } from './ui'

export default function AlunosDaDisciplina({ disciplina }) {
  const [matriculas, setMatriculas] = useState(null)
  const [erro, setErro] = useState('')

  useEffect(() => {
    api
      .get(`/api/disciplinas/${disciplina.id}/alunos`)
      .then(setMatriculas)
      .catch((err) => {
        setErro(err.message)
        setMatriculas([])
      })
  }, [disciplina.id])

  if (matriculas === null) return <Loading texto="Carregando alunos..." />

  return (
    <div>
      <Alert>{erro}</Alert>
      {matriculas.length === 0 ? (
        <Empty titulo="Nenhum aluno inscrito">Os alunos aparecem aqui assim que se matricularem nesta disciplina.</Empty>
      ) : (
        <div className="table-wrap table-plana">
          <table className="table tabela-alunos">
            <thead>
              <tr>
                <th>#</th>
                <th>Aluno</th>
                <th>Matrícula</th>
                <th>Tipo</th>
                <th>Situação</th>
                <th>Inscrito em</th>
              </tr>
            </thead>
            <tbody>
              {matriculas.map((m, i) => (
                <tr key={m.id} className={m.status !== 'ATIVA' ? 'linha-inativa' : undefined}>
                  <td className="muted num cel-ordem">{i + 1}</td>
                  <td className="cel-titulo">
                    <span className="titulo-linha">{m.aluno?.nome}</span>
                  </td>
                  <td data-label="Matrícula" className="mono">
                    {m.aluno?.matricula}
                  </td>
                  <td data-label="Tipo">{TIPO_MATRICULA[m.tipo]}</td>
                  <td data-label="Situação">
                    <Badge status={m.status} rotulos={STATUS_MATRICULA} />
                  </td>
                  <td data-label="Inscrito em" className="data">
                    {formatDataHora(m.dataMatricula)}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}
