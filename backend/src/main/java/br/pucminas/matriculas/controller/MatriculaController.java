package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.InscricaoResponse;
import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.service.MatriculaService;
import br.pucminas.matriculas.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MatriculaController {

    private final MatriculaService matriculaService;
    private final UsuarioService usuarioService;

    @GetMapping("/matriculas")
    public List<Matricula> listar(Authentication auth) {
        return matriculaService.listarDoAluno(usuarioService.atual(auth));
    }

    @PostMapping("/matriculas")
    @ResponseStatus(HttpStatus.CREATED)
    public Matricula matricular(@Valid @RequestBody MatriculaRequest req, Authentication auth) {
        return matriculaService.matricular(usuarioService.atual(auth), req);
    }

    @PatchMapping("/matriculas/{id}/cancelar")
    public Matricula cancelar(@PathVariable String id, Authentication auth) {
        return matriculaService.cancelar(usuarioService.atual(auth), id);
    }

    @GetMapping("/inscricao")
    public InscricaoResponse inscricao(Authentication auth) {
        return matriculaService.inscricao(usuarioService.atual(auth));
    }

    @PostMapping("/inscricao/confirmar")
    @ResponseStatus(HttpStatus.CREATED)
    public Cobranca confirmar(Authentication auth) {
        return matriculaService.confirmarInscricao(usuarioService.atual(auth));
    }
}
