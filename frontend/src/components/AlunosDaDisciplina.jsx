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
        <div className="table-wrap">
          <table className="table">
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
                <tr key={m.id}>
                  <td className="muted">{i + 1}</td>
                  <td>{m.aluno?.nome}</td>
                  <td className="mono">{m.aluno?.matricula}</td>
                  <td>{TIPO_MATRICULA[m.tipo]}</td>
                  <td>
                    <Badge status={m.status} rotulos={STATUS_MATRICULA} />
                  </td>
                  <td>{formatDataHora(m.dataMatricula)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}
