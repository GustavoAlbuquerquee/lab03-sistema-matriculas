package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.ProfessorRequest;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.service.ProfessorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/professores")
@RequiredArgsConstructor
public class ProfessorController {

    private final ProfessorService professorService;

    @GetMapping
    public List<Professor> listar() {
        return professorService.listar();
    }

    @GetMapping("/{id}")
    public Professor buscar(@PathVariable String id) {
        return professorService.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Professor criar(@Valid @RequestBody ProfessorRequest req) {
        return professorService.criar(req);
    }

    @PutMapping("/{id}")
    public Professor atualizar(@PathVariable String id, @Valid @RequestBody ProfessorRequest req) {
        return professorService.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id) {
        professorService.excluir(id);
    }
}
