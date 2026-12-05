package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;

public record ProfessorRequest(
        @NotBlank(message = "Informe o nome do professor") String nome,
        @NotBlank(message = "Informe o login do professor") String login,
        String senha) {
}
