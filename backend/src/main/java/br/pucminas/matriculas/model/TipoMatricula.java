package br.pucminas.matriculas.model;

public enum TipoMatricula {
    OBRIGATORIA(4, "obrigatórias"),
    OPTATIVA(2, "optativas");

    private final int limite;
    private final String descricaoPlural;

    TipoMatricula(int limite, String descricaoPlural) {
        this.limite = limite;
        this.descricaoPlural = descricaoPlural;
    }

    public int getLimite() {
        return limite;
    }

    public String getDescricaoPlural() {
        return descricaoPlural;
    }
}
