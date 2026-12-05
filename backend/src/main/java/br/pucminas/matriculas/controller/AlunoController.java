package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.AlunoRequest;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.service.AlunoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alunos")
@RequiredArgsConstructor
public class AlunoController {

    private final AlunoService alunoService;

    @GetMapping
    public List<Aluno> listar() {
        return alunoService.listar();
    }

    @GetMapping("/{id}")
    public Aluno buscar(@PathVariable String id) {
        return alunoService.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Aluno criar(@Valid @RequestBody AlunoRequest req) {
        return alunoService.criar(req);
    }

    @PutMapping("/{id}")
    public Aluno atualizar(@PathVariable String id, @Valid @RequestBody AlunoRequest req) {
        return alunoService.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id) {
        alunoService.excluir(id);
    }
}
