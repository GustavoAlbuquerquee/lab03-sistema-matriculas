package br.pucminas.matriculas.config;

import br.pucminas.matriculas.dto.AlunoRequest;
import br.pucminas.matriculas.dto.CursoRequest;
import br.pucminas.matriculas.dto.DisciplinaRequest;
import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.dto.PeriodoRequest;
import br.pucminas.matriculas.dto.ProfessorRequest;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.Secretaria;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.repository.SecretariaRepository;
import br.pucminas.matriculas.service.AlunoService;
import br.pucminas.matriculas.service.CursoService;
import br.pucminas.matriculas.service.DisciplinaService;
import br.pucminas.matriculas.service.MatriculaService;
import br.pucminas.matriculas.service.PeriodoMatriculaService;
import br.pucminas.matriculas.service.ProfessorService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private static final String SENHA_PADRAO = "123456";

    private final SecretariaRepository secretariaRepository;
    private final PasswordEncoder passwordEncoder;
    private final CursoService cursoService;
    private final ProfessorService professorService;
    private final AlunoService alunoService;
    private final DisciplinaService disciplinaService;
    private final PeriodoMatriculaService periodoService;
    private final MatriculaService matriculaService;

    @Override
    public void run(String... args) {
        if (secretariaRepository.count() > 0) {
            return;
        }
        criarSecretaria();

        Curso curso = cursoService.criar(new CursoRequest("Engenharia de Software", 240));
        Professor ana = professorService.criar(new ProfessorRequest("Ana Paula Ribeiro", "prof.ana", SENHA_PADRAO));
        Professor carlos = professorService.criar(new ProfessorRequest("Carlos Eduardo Lima", "prof.carlos", SENHA_PADRAO));
        Professor marina = professorService.criar(new ProfessorRequest("Marina Costa Alves", "prof.marina", SENHA_PADRAO));

        LocalDate hoje = LocalDate.now();
        String semestre = proximoSemestre(hoje);
        periodoService.abrir(new PeriodoRequest(semestre, hoje, hoje.plusDays(30)));

        Disciplina algoritmos = criarDisciplina("ES101", "Algoritmos e Estruturas de Dados", 4, curso, ana, semestre);
        Disciplina bancoDados = criarDisciplina("ES102", "Banco de Dados", 4, curso, carlos, semestre);
        criarDisciplina("ES103", "Engenharia de Requisitos", 4, curso, marina, semestre);
        Disciplina web = criarDisciplina("ES104", "Desenvolvimento Web", 4, curso, ana, semestre);
        criarDisciplina("ES105", "Arquitetura de Software", 4, curso, carlos, semestre);
        criarDisciplina("ES106", "Testes de Software", 4, curso, marina, semestre);
        Disciplina nuvem = criarDisciplina("ES107", "Computação em Nuvem", 2, curso, ana, semestre);
        Disciplina ihc = criarDisciplina("ES108", "Interação Humano-Computador", 2, curso, carlos, semestre);
        criarDisciplina("ES109", "Empreendedorismo e Inovação", 2, curso, marina, semestre);

        Aluno joao = criarAluno("João Pedro Silva", "joao", "2025001", curso);
        Aluno maria = criarAluno("Maria Fernanda Souza", "maria", "2025002", curso);
        Aluno pedro = criarAluno("Pedro Henrique Costa", "pedro", "2025003", curso);
        Aluno anaClara = criarAluno("Ana Clara Martins", "ana.clara", "2025004", curso);
        criarAluno("Lucas Oliveira Santos", "lucas", "2025005", curso);
        criarAluno("Beatriz Almeida Rocha", "beatriz", "2025006", curso);

        matricular(joao, algoritmos, TipoMatricula.OBRIGATORIA);
        matricular(joao, bancoDados, TipoMatricula.OBRIGATORIA);
        matricular(joao, web, TipoMatricula.OBRIGATORIA);
        matricular(maria, algoritmos, TipoMatricula.OBRIGATORIA);
        matricular(maria, web, TipoMatricula.OBRIGATORIA);
        matricular(maria, nuvem, TipoMatricula.OPTATIVA);
        matricular(pedro, algoritmos, TipoMatricula.OBRIGATORIA);
        matricular(pedro, bancoDados, TipoMatricula.OBRIGATORIA);
        matricular(anaClara, web, TipoMatricula.OBRIGATORIA);
        matricular(anaClara, ihc, TipoMatricula.OPTATIVA);
    }

    private void criarSecretaria() {
        Secretaria secretaria = new Secretaria();
        secretaria.setLogin("secretaria");
        secretaria.setNome("Secretaria Acadêmica");
        secretaria.setSenhaHash(passwordEncoder.encode(SENHA_PADRAO));
        secretariaRepository.save(secretaria);
    }

    private Disciplina criarDisciplina(String codigo, String nome, int creditos, Curso curso, Professor professor,
                                       String semestre) {
        return disciplinaService.criar(new DisciplinaRequest(codigo, nome, creditos, curso.getId(), professor.getId(),
                semestre, Disciplina.MAXIMO_ALUNOS));
    }

    private Aluno criarAluno(String nome, String login, String matricula, Curso curso) {
        return alunoService.criar(new AlunoRequest(nome, login, SENHA_PADRAO, matricula, curso.getId()));
    }

    private void matricular(Aluno aluno, Disciplina disciplina, TipoMatricula tipo) {
        matriculaService.matricular(aluno, new MatriculaRequest(disciplina.getId(), tipo));
    }

    private static String proximoSemestre(LocalDate hoje) {
        return hoje.getMonthValue() <= 6 ? hoje.getYear() + "/2" : (hoje.getYear() + 1) + "/1";
    }
}
