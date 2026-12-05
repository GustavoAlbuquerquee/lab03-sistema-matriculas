package br.pucminas.matriculas;

import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.TipoMatricula;

public final class TestData {

    public static final String SEMESTRE = "2027/1";

    private TestData() {
    }

    public static Curso curso(String id) {
        Curso curso = new Curso();
        curso.setId(id);
        curso.setNome("Engenharia de Software");
        curso.setCreditos(240);
        return curso;
    }

    public static Aluno aluno(String id, Curso curso) {
        Aluno aluno = new Aluno();
        aluno.setId(id);
        aluno.setLogin("aluno-" + id);
        aluno.setNome("Aluno " + id);
        aluno.setMatricula("M-" + id);
        aluno.setCurso(curso);
        return aluno;
    }

    public static Professor professor(String id) {
        Professor professor = new Professor();
        professor.setId(id);
        professor.setLogin("prof-" + id);
        professor.setNome("Professor " + id);
        return professor;
    }

    public static Disciplina disciplina(String id, Curso curso, int creditos) {
        Disciplina disciplina = new Disciplina();
        disciplina.setId(id);
        disciplina.setCodigo(id.toUpperCase());
        disciplina.setNome("Disciplina " + id);
        disciplina.setCreditos(creditos);
        disciplina.setCurso(curso);
        disciplina.setSemestre(SEMESTRE);
        return disciplina;
    }

    public static Matricula matricula(String id, Aluno aluno, Disciplina disciplina, TipoMatricula tipo) {
        Matricula matricula = new Matricula(aluno, disciplina, tipo);
        matricula.setId(id);
        return matricula;
    }
}
