package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.CursoRequest;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.service.CursoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cursos")
@RequiredArgsConstructor
public class CursoController {

    private final CursoService cursoService;

    @GetMapping
    public List<Curso> listar() {
        return cursoService.listar();
    }

    @GetMapping("/{id}")
    public Curso detalhar(@PathVariable String id) {
        return cursoService.detalhar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Curso criar(@Valid @RequestBody CursoRequest req) {
        return cursoService.criar(req);
    }

    @PutMapping("/{id}")
    public Curso atualizar(@PathVariable String id, @Valid @RequestBody CursoRequest req) {
        return cursoService.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id) {
        cursoService.excluir(id);
    }
}
