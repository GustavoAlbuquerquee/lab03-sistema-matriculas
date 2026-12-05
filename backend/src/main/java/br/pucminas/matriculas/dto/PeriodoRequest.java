package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record PeriodoRequest(
        @NotBlank(message = "Informe o semestre do período")
        @Pattern(regexp = "[0-9]{4}/[12]", message = "O semestre deve estar no formato AAAA/1 ou AAAA/2") String semestre,
        @NotNull(message = "Informe a data de início do período") LocalDate dataInicio,
        @NotNull(message = "Informe a data de término do período") LocalDate dataFim) {
}
