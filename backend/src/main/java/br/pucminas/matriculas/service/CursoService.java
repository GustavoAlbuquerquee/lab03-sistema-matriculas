package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.CursoRequest;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CursoService {

    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final AlunoRepository alunoRepository;

    public List<Curso> listar() {
        List<Curso> cursos = cursoRepository.findAllByOrderByNomeAsc();
        cursos.forEach(this::carregarDisciplinas);
        return cursos;
    }

    public Curso detalhar(String id) {
        Curso curso = buscar(id);
        carregarDisciplinas(curso);
        return curso;
    }

    public Curso buscar(String id) {
        return cursoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Curso não encontrado"));
    }

    public Curso criar(CursoRequest req) {
        String nome = req.nome().trim();
        if (cursoRepository.existsByNome(nome)) {
            throw new RegraNegocioException("Já existe um curso chamado \"" + nome + "\"");
        }
        Curso curso = new Curso();
        curso.setNome(nome);
        curso.setCreditos(req.creditos());
        return cursoRepository.save(curso);
    }

    public Curso atualizar(String id, CursoRequest req) {
        Curso curso = buscar(id);
        String nome = req.nome().trim();
        if (!curso.getNome().equals(nome) && cursoRepository.existsByNome(nome)) {
            throw new RegraNegocioException("Já existe um curso chamado \"" + nome + "\"");
        }
        curso.setNome(nome);
        curso.setCreditos(req.creditos());
        Curso salvo = cursoRepository.save(curso);
        carregarDisciplinas(salvo);
        return salvo;
    }

    public void excluir(String id) {
        Curso curso = buscar(id);
        if (disciplinaRepository.existsByCurso(curso)) {
            throw new RegraNegocioException("O curso possui disciplinas cadastradas e não pode ser excluído");
        }
        if (alunoRepository.existsByCurso(curso)) {
            throw new RegraNegocioException("O curso possui alunos vinculados e não pode ser excluído");
        }
        cursoRepository.delete(curso);
    }

    private void carregarDisciplinas(Curso curso) {
        curso.setDisciplinas(disciplinaRepository.findByCursoOrderBySemestreDescCodigoAsc(curso));
    }
}
