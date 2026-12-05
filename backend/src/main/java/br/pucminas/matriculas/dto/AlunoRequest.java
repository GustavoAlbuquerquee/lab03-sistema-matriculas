package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;

public record AlunoRequest(
        @NotBlank(message = "Informe o nome do aluno") String nome,
        @NotBlank(message = "Informe o login do aluno") String login,
        String senha,
        @NotBlank(message = "Informe o número de matrícula do aluno") String matricula,
        @NotBlank(message = "Selecione o curso do aluno") String cursoId) {
}
