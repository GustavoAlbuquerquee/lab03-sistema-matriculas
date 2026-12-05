package br.pucminas.matriculas.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;

@Getter
@Setter
public abstract class Usuario {

    @Id
    private String id;

    @Indexed(unique = true)
    private String login;

    @JsonIgnore
    private String senhaHash;

    private String nome;

    @Setter(AccessLevel.NONE)
    private Perfil perfil;

    protected Usuario(Perfil perfil) {
        this.perfil = perfil;
    }
}
