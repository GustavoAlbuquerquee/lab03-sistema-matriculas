package br.pucminas.matriculas.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Document(collection = "periodos")
@Getter
@Setter
@NoArgsConstructor
public class PeriodoMatricula {

    @Id
    private String id;

    @Indexed(unique = true)
    private String semestre;

    private LocalDate dataInicio;

    private LocalDate dataFim;

    private boolean aberto = true;

    private LocalDateTime dataEncerramento;

    public PeriodoMatricula(String semestre, LocalDate dataInicio, LocalDate dataFim) {
        this.semestre = semestre;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
    }

    public boolean permiteMatricula(LocalDate data) {
        return aberto && !data.isBefore(dataInicio) && !data.isAfter(dataFim);
    }

    public void encerrar() {
        this.aberto = false;
        this.dataEncerramento = LocalDateTime.now();
    }
}
