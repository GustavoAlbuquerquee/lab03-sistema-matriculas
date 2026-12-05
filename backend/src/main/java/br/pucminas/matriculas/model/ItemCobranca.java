package br.pucminas.matriculas.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemCobranca {

    private String disciplinaId;

    private String codigo;

    private String nome;

    private int creditos;

    private BigDecimal valor;
}
