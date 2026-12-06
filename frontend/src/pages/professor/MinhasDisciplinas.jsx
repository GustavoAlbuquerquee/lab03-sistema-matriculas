import { useEffect, useState } from 'react'
import { api } from '../../api'
import AlunosDaDisciplina from '../../components/AlunosDaDisciplina'
import { IconeSeta } from '../../components/icones'
import { Alert, Badge, Empty, Loading, Lotacao, PageHeader } from '../../components/ui'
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
        <div className="registro">
          {disciplinas.map((d) => (
            <article key={d.id} className={`registro-item${aberta === d.id ? ' registro-aberto' : ''}`}>
              <div className="registro-cota">
                <span className="mono cota-codigo">{d.codigo}</span>
                <span className="cota-semestre">{d.semestre}</span>
              </div>
              <div className="registro-corpo">
                <div className="registro-topo">
                  <div className="registro-info">
                    <h2>{d.nome}</h2>
                    <p className="muted">
                      {d.curso?.nome} · {d.creditos} créditos · {d.inscritos} de {d.vagas} vagas ocupadas
                    </p>
                    <Lotacao inscritos={d.inscritos} vagas={d.vagas} />
                  </div>
                  <div className="registro-acoes">
                    <Badge status={d.status} rotulos={STATUS_DISCIPLINA} />
                    <button
                      type="button"
                      className="btn btn-ghost btn-sm btn-alternar"
                      aria-expanded={aberta === d.id}
                      onClick={() => setAberta(aberta === d.id ? null : d.id)}
                    >
                      {aberta === d.id ? 'Ocultar alunos' : 'Ver alunos'}
                      <IconeSeta tamanho={16} className="seta" />
                    </button>
                  </div>
                </div>
                {aberta === d.id && (
                  <div className="registro-detalhe">
                    <AlunosDaDisciplina disciplina={d} />
                  </div>
                )}
              </div>
            </article>
          ))}
        </div>
      )}
    </section>
  )
}
