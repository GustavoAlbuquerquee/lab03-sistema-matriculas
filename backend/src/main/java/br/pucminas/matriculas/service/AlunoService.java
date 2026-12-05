package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.AlunoRequest;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlunoService {

    private final AlunoRepository alunoRepository;
    private final MatriculaRepository matriculaRepository;
    private final CursoService cursoService;
    private final UsuarioService usuarioService;

    public List<Aluno> listar() {
        return alunoRepository.findAllByOrderByNomeAsc();
    }

    public Aluno buscar(String id) {
        return alunoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado"));
    }

    public Aluno criar(AlunoRequest req) {
        String login = req.login().trim();
        String numero = req.matricula().trim();
        usuarioService.validarLoginDisponivel(login);
        if (alunoRepository.existsByMatricula(numero)) {
            throw new RegraNegocioException("Já existe um aluno com a matrícula " + numero);
        }
        Aluno aluno = new Aluno();
        preencher(aluno, req, login, numero);
        aluno.setSenhaHash(usuarioService.codificarSenha(req.senha()));
        return alunoRepository.save(aluno);
    }

    public Aluno atualizar(String id, AlunoRequest req) {
        Aluno aluno = buscar(id);
        String login = req.login().trim();
        String numero = req.matricula().trim();
        if (!aluno.getLogin().equals(login)) {
            usuarioService.validarLoginDisponivel(login);
        }
        if (!aluno.getMatricula().equals(numero) && alunoRepository.existsByMatricula(numero)) {
            throw new RegraNegocioException("Já existe um aluno com a matrícula " + numero);
        }
        preencher(aluno, req, login, numero);
        if (req.senha() != null && !req.senha().isBlank()) {
            aluno.setSenhaHash(usuarioService.codificarSenha(req.senha()));
        }
        return alunoRepository.save(aluno);
    }

    public void excluir(String id) {
        Aluno aluno = buscar(id);
        if (matriculaRepository.existsByAluno(aluno)) {
            throw new RegraNegocioException("O aluno possui matrículas registradas e não pode ser excluído");
        }
        alunoRepository.delete(aluno);
    }

    private void preencher(Aluno aluno, AlunoRequest req, String login, String numero) {
        aluno.setNome(req.nome().trim());
        aluno.setLogin(login);
        aluno.setMatricula(numero);
        aluno.setCurso(cursoService.buscar(req.cursoId()));
    }
}
