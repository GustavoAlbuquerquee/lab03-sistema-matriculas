package br.pucminas.matriculas.model;

import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "secretarias")
public class Secretaria extends Usuario {

    public Secretaria() {
        super(Perfil.SECRETARIA);
    }
}
