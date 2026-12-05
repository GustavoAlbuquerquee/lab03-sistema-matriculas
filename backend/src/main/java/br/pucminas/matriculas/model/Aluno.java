package br.pucminas.matriculas.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

@Document(collection = "alunos")
@Getter
@Setter
public class Aluno extends Usuario {

    @Indexed(unique = true)
    private String matricula;

    @DocumentReference
    @JsonIgnoreProperties("disciplinas")
    private Curso curso;

    public Aluno() {
        super(Perfil.ALUNO);
    }
}
