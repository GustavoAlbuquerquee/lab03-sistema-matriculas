package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.ProfessorRequest;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProfessorService {

    private final ProfessorRepository professorRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final UsuarioService usuarioService;

    public List<Professor> listar() {
        return professorRepository.findAllByOrderByNomeAsc();
    }

    public Professor buscar(String id) {
        return professorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor não encontrado"));
    }

    public Professor criar(ProfessorRequest req) {
        String login = req.login().trim();
        usuarioService.validarLoginDisponivel(login);
        Professor professor = new Professor();
        professor.setNome(req.nome().trim());
        professor.setLogin(login);
        professor.setSenhaHash(usuarioService.codificarSenha(req.senha()));
        return professorRepository.save(professor);
    }

    public Professor atualizar(String id, ProfessorRequest req) {
        Professor professor = buscar(id);
        String login = req.login().trim();
        if (!professor.getLogin().equals(login)) {
            usuarioService.validarLoginDisponivel(login);
        }
        professor.setNome(req.nome().trim());
        professor.setLogin(login);
        if (req.senha() != null && !req.senha().isBlank()) {
            professor.setSenhaHash(usuarioService.codificarSenha(req.senha()));
        }
        return professorRepository.save(professor);
    }

    public void excluir(String id) {
        Professor professor = buscar(id);
        if (disciplinaRepository.existsByProfessor(professor)) {
            throw new RegraNegocioException("O professor é responsável por disciplinas e não pode ser excluído");
        }
        professorRepository.delete(professor);
    }
}
