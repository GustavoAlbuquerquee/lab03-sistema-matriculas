import { useEffect, useState } from 'react'
import { api } from '../../api'
import AlunosDaDisciplina from '../../components/AlunosDaDisciplina'
import { Alert, Badge, Empty, Loading, PageHeader } from '../../components/ui'
import { STATUS_DISCIPLINA } from '../../util'

export default function MinhasDisciplinas() {
  const [disciplinas, setDisciplinas] = useState(null)
  const [aberta, setAberta] = useState(null)
  const [erro, setErro] = useState('')

  useEffect(() => {
    api
      .get('/api/disciplinas/minhas')
      .then((lista) => {
        setDisciplinas(lista)
        if (lista.length > 0) setAberta(lista[0].id)
      })
      .catch((err) => {
        setErro(err.message)
        setDisciplinas([])
      })
  }, [])

  if (disciplinas === null) return <Loading />

  return (
    <section>
      <PageHeader titulo="Minhas disciplinas" descricao="Disciplinas sob sua responsabilidade e os alunos matriculados em cada uma." />
      <Alert>{erro}</Alert>
      {disciplinas.length === 0 ? (
        <Empty titulo="Nenhuma disciplina atribuída a você" />
      ) : (
        <div className="lista-cards">
          {disciplinas.map((d) => (
            <article key={d.id} className="card">
              <div className="card-head">
                <div>
                  <span className="eyebrow">
                    {d.codigo} · {d.semestre}
                  </span>
                  <h2>{d.nome}</h2>
                  <p className="muted">
                    {d.curso?.nome} · {d.creditos} créditos · {d.inscritos} de {d.vagas} vagas ocupadas
                  </p>
                </div>
                <div className="page-actions">
                  <Badge status={d.status} rotulos={STATUS_DISCIPLINA} />
                  <button type="button" className="btn btn-ghost btn-sm" onClick={() => setAberta(aberta === d.id ? null : d.id)}>
                    {aberta === d.id ? 'Ocultar alunos' : 'Ver alunos'}
                  </button>
                </div>
              </div>
              {aberta === d.id && <AlunosDaDisciplina disciplina={d} />}
            </article>
          ))}
        </div>
      )}
    </section>
  )
}
