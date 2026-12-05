package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.service.SistemaCobrancas;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cobrancas")
@RequiredArgsConstructor
public class CobrancaController {

    private final SistemaCobrancas sistemaCobrancas;

    @GetMapping
    public List<Cobranca> listar() {
        return sistemaCobrancas.listar();
    }
}
