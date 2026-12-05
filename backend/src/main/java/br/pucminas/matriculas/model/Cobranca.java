package br.pucminas.matriculas.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Document(collection = "cobrancas")
@Getter
@Setter
@NoArgsConstructor
public class Cobranca {

    @Id
    private String id;

    @DocumentReference
    private Aluno aluno;

    private String semestre;

    private List<ItemCobranca> itens = new ArrayList<>();

    private int totalCreditos;

    private BigDecimal valorTotal = BigDecimal.ZERO;

    private StatusCobranca status = StatusCobranca.EMITIDA;

    private LocalDateTime dataGeracao = LocalDateTime.now();

    public Cobranca(Aluno aluno, String semestre) {
        this.aluno = aluno;
        this.semestre = semestre;
    }

    public void adicionarItem(Disciplina disciplina, BigDecimal valorPorCredito) {
        BigDecimal valor = valorPorCredito.multiply(BigDecimal.valueOf(disciplina.getCreditos()));
        itens.add(new ItemCobranca(disciplina.getId(), disciplina.getCodigo(), disciplina.getNome(),
                disciplina.getCreditos(), valor));
        totalCreditos += disciplina.getCreditos();
        valorTotal = valorTotal.add(valor);
    }

    public boolean correspondeA(List<Matricula> matriculas) {
        Set<String> cobradas = itens.stream().map(ItemCobranca::getDisciplinaId).collect(Collectors.toSet());
        Set<String> ativas = matriculas.stream()
                .filter(Matricula::isAtiva)
                .map(m -> m.getDisciplina().getId())
                .collect(Collectors.toSet());
        return cobradas.equals(ativas);
    }

    public void substituir() {
        this.status = StatusCobranca.SUBSTITUIDA;
    }

    public void cancelar() {
        this.status = StatusCobranca.CANCELADA;
    }
}
