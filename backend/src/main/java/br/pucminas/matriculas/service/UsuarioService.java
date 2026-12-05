package br.pucminas.matriculas.service;

import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;
import br.pucminas.matriculas.repository.SecretariaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UsuarioService implements UserDetailsService {

    private static final int TAMANHO_MINIMO_SENHA = 6;

    private final SecretariaRepository secretariaRepository;
    private final ProfessorRepository professorRepository;
    private final AlunoRepository alunoRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String login) {
        Usuario usuario = buscarPorLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
        return User.withUsername(usuario.getLogin())
                .password(usuario.getSenhaHash())
                .roles(usuario.getPerfil().name())
                .build();
    }

    public Optional<Usuario> buscarPorLogin(String login) {
        return secretariaRepository.findByLogin(login).map(Usuario.class::cast)
                .or(() -> professorRepository.findByLogin(login).map(Usuario.class::cast))
                .or(() -> alunoRepository.findByLogin(login).map(Usuario.class::cast));
    }

    public Usuario atual(Authentication auth) {
        return buscarPorLogin(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não autenticado"));
    }

    public void validarLoginDisponivel(String login) {
        if (secretariaRepository.existsByLogin(login) || professorRepository.existsByLogin(login)
                || alunoRepository.existsByLogin(login)) {
            throw new RegraNegocioException("O login \"" + login + "\" já está em uso");
        }
    }

    public String codificarSenha(String senha) {
        if (senha == null || senha.length() < TAMANHO_MINIMO_SENHA) {
            throw new RegraNegocioException("A senha deve ter pelo menos " + TAMANHO_MINIMO_SENHA + " caracteres");
        }
        return passwordEncoder.encode(senha);
    }
}
