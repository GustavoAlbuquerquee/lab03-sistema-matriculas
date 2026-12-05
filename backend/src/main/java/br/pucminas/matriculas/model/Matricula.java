package br.pucminas.matriculas.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

import java.time.LocalDateTime;

@Document(collection = "matriculas")
@CompoundIndex(name = "aluno_semestre", def = "{ 'aluno': 1, 'semestre': 1 }")
@Getter
@Setter
@NoArgsConstructor
public class Matricula {

    @Id
    private String id;

    @DocumentReference
    private Aluno aluno;

    @DocumentReference
    private Disciplina disciplina;

    private String semestre;

    private TipoMatricula tipo;

    private StatusMatricula status = StatusMatricula.ATIVA;

    private LocalDateTime dataMatricula = LocalDateTime.now();

    private LocalDateTime dataCancelamento;

    public Matricula(Aluno aluno, Disciplina disciplina, TipoMatricula tipo) {
        this.aluno = aluno;
        this.disciplina = disciplina;
        this.semestre = disciplina.getSemestre();
        this.tipo = tipo;
    }

    public boolean isAtiva() {
        return status == StatusMatricula.ATIVA;
    }

    public void cancelar() {
        this.status = StatusMatricula.CANCELADA;
        this.dataCancelamento = LocalDateTime.now();
    }

    public void cancelarPorDisciplina() {
        this.status = StatusMatricula.DISCIPLINA_CANCELADA;
        this.dataCancelamento = LocalDateTime.now();
    }
}
