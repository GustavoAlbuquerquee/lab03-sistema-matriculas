package br.pucminas.matriculas.model;

import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "professores")
public class Professor extends Usuario {

    public Professor() {
        super(Perfil.PROFESSOR);
    }
}
