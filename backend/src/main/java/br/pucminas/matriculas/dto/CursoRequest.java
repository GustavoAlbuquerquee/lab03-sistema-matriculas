package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CursoRequest(
        @NotBlank(message = "Informe o nome do curso") String nome,
        @NotNull(message = "Informe o número de créditos do curso")
        @Positive(message = "O número de créditos do curso deve ser maior que zero") Integer creditos) {
}
