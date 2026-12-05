package br.pucminas.matriculas.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

@Document(collection = "disciplinas")
@CompoundIndex(name = "codigo_semestre", def = "{ 'codigo': 1, 'semestre': 1 }", unique = true)
@Getter
@Setter
@NoArgsConstructor
public class Disciplina {

    public static final int MAXIMO_ALUNOS = 60;
    public static final int MINIMO_ALUNOS = 3;

    @Id
    private String id;

    private String codigo;

    private String nome;

    private int creditos;

    @DocumentReference
    @JsonIgnoreProperties("disciplinas")
    private Curso curso;

    @DocumentReference
    private Professor professor;

    private String semestre;

    private int vagas = MAXIMO_ALUNOS;

    private int inscritos;

    private StatusDisciplina status = StatusDisciplina.ABERTA;

    public int getVagasDisponiveis() {
        return Math.max(vagas - inscritos, 0);
    }

    public boolean aceitaInscricoes() {
        return status == StatusDisciplina.ABERTA && inscritos < vagas;
    }

    public boolean emPeriodoDeInscricao() {
        return status == StatusDisciplina.ABERTA || status == StatusDisciplina.ENCERRADA;
    }

    public void atualizarInscritos(long total) {
        this.inscritos = (int) total;
        if (emPeriodoDeInscricao()) {
            this.status = inscritos >= vagas ? StatusDisciplina.ENCERRADA : StatusDisciplina.ABERTA;
        }
    }

    public void encerrarPeriodo() {
        this.status = inscritos >= MINIMO_ALUNOS ? StatusDisciplina.ATIVA : StatusDisciplina.CANCELADA;
    }
}
