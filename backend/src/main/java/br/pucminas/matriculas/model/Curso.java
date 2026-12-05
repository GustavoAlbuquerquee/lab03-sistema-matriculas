package br.pucminas.matriculas.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Document(collection = "cursos")
@Getter
@Setter
@NoArgsConstructor
public class Curso {

    @Id
    private String id;

    @Indexed(unique = true)
    private String nome;

    private int creditos;

    @Transient
    @JsonIgnoreProperties("curso")
    private List<Disciplina> disciplinas = new ArrayList<>();
}
