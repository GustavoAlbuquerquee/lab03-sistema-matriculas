package br.pucminas.matriculas.service;

import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.StatusCobranca;
import br.pucminas.matriculas.repository.CobrancaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class CobrancaService implements SistemaCobrancas {

    private final CobrancaRepository cobrancaRepository;
    private final BigDecimal valorPorCredito;

    public CobrancaService(CobrancaRepository cobrancaRepository,
                           @Value("${app.cobranca.valor-por-credito:150.00}") BigDecimal valorPorCredito) {
        this.cobrancaRepository = cobrancaRepository;
        this.valorPorCredito = valorPorCredito;
    }

    @Override
    public Optional<Cobranca> notificarInscricao(Aluno aluno, String semestre, List<Matricula> matriculas) {
        List<Matricula> ativas = matriculas.stream().filter(Matricula::isAtiva).toList();
        List<Cobranca> anteriores = cobrancaRepository.findByAlunoAndSemestreAndStatus(aluno, semestre, StatusCobranca.EMITIDA);
        for (Cobranca anterior : anteriores) {
            if (ativas.isEmpty()) {
                anterior.cancelar();
            } else {
                anterior.substituir();
            }
        }
        cobrancaRepository.saveAll(anteriores);
        if (ativas.isEmpty()) {
            return Optional.empty();
        }
        Cobranca cobranca = new Cobranca(aluno, semestre);
        ativas.forEach(m -> cobranca.adicionarItem(m.getDisciplina(), valorPorCredito));
        return Optional.of(cobrancaRepository.save(cobranca));
    }

    @Override
    public Optional<Cobranca> buscarVigente(Aluno aluno, String semestre) {
        return cobrancaRepository.findByAlunoAndSemestreAndStatus(aluno, semestre, StatusCobranca.EMITIDA).stream().findFirst();
    }

    @Override
    public List<Cobranca> listarVigentes(String semestre) {
        return cobrancaRepository.findBySemestreAndStatus(semestre, StatusCobranca.EMITIDA);
    }

    @Override
    public List<Cobranca> listar() {
        return cobrancaRepository.findAllByOrderByDataGeracaoDesc();
    }
}
