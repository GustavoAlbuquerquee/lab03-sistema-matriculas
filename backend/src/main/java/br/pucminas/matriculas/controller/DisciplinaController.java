package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.DisciplinaRequest;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.service.DisciplinaService;
import br.pucminas.matriculas.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/disciplinas")
@RequiredArgsConstructor
public class DisciplinaController {

    private final DisciplinaService disciplinaService;
    private final UsuarioService usuarioService;

    @GetMapping
    public List<Disciplina> listar() {
        return disciplinaService.listar();
    }

    @GetMapping("/ofertadas")
    public List<Disciplina> ofertadas(Authentication auth) {
        return disciplinaService.ofertadas(usuarioService.atual(auth));
    }

    @GetMapping("/minhas")
    public List<Disciplina> minhas(Authentication auth) {
        return disciplinaService.doProfessor(usuarioService.atual(auth));
    }

    @GetMapping("/{id}/alunos")
    public List<Matricula> alunos(@PathVariable String id, Authentication auth) {
        return disciplinaService.alunosMatriculados(id, usuarioService.atual(auth));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Disciplina criar(@Valid @RequestBody DisciplinaRequest req) {
        return disciplinaService.criar(req);
    }

    @PutMapping("/{id}")
    public Disciplina atualizar(@PathVariable String id, @Valid @RequestBody DisciplinaRequest req) {
        return disciplinaService.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id) {
        disciplinaService.excluir(id);
    }
}
