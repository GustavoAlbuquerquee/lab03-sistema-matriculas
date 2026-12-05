package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record DisciplinaRequest(
        @NotBlank(message = "Informe o código da disciplina") String codigo,
        @NotBlank(message = "Informe o nome da disciplina") String nome,
        @NotNull(message = "Informe os créditos da disciplina")
        @Positive(message = "Os créditos da disciplina devem ser maiores que zero") Integer creditos,
        @NotBlank(message = "Selecione o curso da disciplina") String cursoId,
        @NotBlank(message = "Selecione o professor da disciplina") String professorId,
        @NotBlank(message = "Informe o semestre da disciplina")
        @Pattern(regexp = "[0-9]{4}/[12]", message = "O semestre deve estar no formato AAAA/1 ou AAAA/2") String semestre,
        @Min(value = 3, message = "A disciplina deve ter pelo menos 3 vagas")
        @Max(value = 60, message = "Cada disciplina pode ter no máximo 60 alunos") Integer vagas) {
}
