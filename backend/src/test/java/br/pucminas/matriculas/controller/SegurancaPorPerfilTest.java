package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.config.SecurityConfig;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.service.CursoService;
import br.pucminas.matriculas.service.DisciplinaService;
import br.pucminas.matriculas.service.MatriculaService;
import br.pucminas.matriculas.service.UsuarioService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {CursoController.class, DisciplinaController.class, MatriculaController.class})
@Import(SecurityConfig.class)
class SegurancaPorPerfilTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CursoService cursoService;

    @MockitoBean
    private DisciplinaService disciplinaService;

    @MockitoBean
    private MatriculaService matriculaService;

    @MockitoBean
    private UsuarioService usuarioService;

    @Test
    @DisplayName("Requisição sem login recebe 401")
    void semLogin() throws Exception {
        mvc.perform(get("/api/cursos")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "SECRETARIA")
    @DisplayName("Secretaria acessa o cadastro de cursos")
    void secretariaAcessaCursos() throws Exception {
        when(cursoService.listar()).thenReturn(List.of());
        mvc.perform(get("/api/cursos")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ALUNO")
    @DisplayName("Aluno não acessa o cadastro de cursos")
    void alunoNaoAcessaCursos() throws Exception {
        mvc.perform(get("/api/cursos")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "PROFESSOR")
    @DisplayName("Professor não realiza matrículas")
    void professorNaoMatricula() throws Exception {
        mvc.perform(post("/api/matriculas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"disciplinaId\":\"d1\",\"tipo\":\"OBRIGATORIA\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "SECRETARIA")
    @DisplayName("Secretaria não consulta as disciplinas ofertadas ao aluno")
    void secretariaNaoVeOfertadas() throws Exception {
        mvc.perform(get("/api/disciplinas/ofertadas")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "joao", roles = "ALUNO")
    @DisplayName("Erro de regra de negócio retorna 422 com a mensagem em português")
    void regraDeNegocioRetorna422() throws Exception {
        when(usuarioService.atual(any())).thenReturn(new Aluno());
        when(matriculaService.matricular(any(), any()))
                .thenThrow(new RegraNegocioException("Limite atingido: é permitido se matricular em no máximo 4 disciplinas obrigatórias por semestre"));

        mvc.perform(post("/api/matriculas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"disciplinaId\":\"d1\",\"tipo\":\"OBRIGATORIA\"}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.message").value("Limite atingido: é permitido se matricular em no máximo 4 disciplinas obrigatórias por semestre"));
    }

    @Test
    @WithMockUser(username = "joao", roles = "ALUNO")
    @DisplayName("Requisição de matrícula sem disciplina retorna 400 com a validação")
    void validacaoRetorna400() throws Exception {
        mvc.perform(post("/api/matriculas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"OBRIGATORIA\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Selecione a disciplina"));
    }
}
