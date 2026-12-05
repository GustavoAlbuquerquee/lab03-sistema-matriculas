package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.EncerramentoResponse;
import br.pucminas.matriculas.dto.PeriodoRequest;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.service.PeriodoMatriculaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/periodos")
@RequiredArgsConstructor
public class PeriodoMatriculaController {

    private final PeriodoMatriculaService periodoService;

    @GetMapping
    public List<PeriodoMatricula> listar() {
        return periodoService.listar();
    }

    @GetMapping("/atual")
    public ResponseEntity<PeriodoMatricula> atual() {
        return periodoService.atual()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PeriodoMatricula abrir(@Valid @RequestBody PeriodoRequest req) {
        return periodoService.abrir(req);
    }

    @PatchMapping("/{id}/encerrar")
    public EncerramentoResponse encerrar(@PathVariable String id) {
        return periodoService.encerrar(id);
    }
}
