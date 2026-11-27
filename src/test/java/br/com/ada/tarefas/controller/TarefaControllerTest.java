package br.com.ada.tarefas.controller;

import br.com.ada.tarefas.dto.TarefaRequest;
import br.com.ada.tarefas.dto.TarefaResponse;
import br.com.ada.tarefas.exception.ApiExceptionHandler;
import br.com.ada.tarefas.exception.TarefaNaoEncontradaException;
import br.com.ada.tarefas.service.TarefaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class TarefaControllerTest {

    // O Controller conhece o Service, mas NAO usa Entity nem Repository.
    @Mock
    private TarefaService tarefaService;

    @InjectMocks
    private TarefaController tarefaController;

    private MockMvc mockMvc;

    @BeforeEach
    void configurarMockMvc() {
        // Teste de Controller isolado, sem iniciar toda a aplicacao.
        this.mockMvc = MockMvcBuilders.standaloneSetup(tarefaController)
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void givenTarefasExistentes_whenListar_thenRetornarStatus200() throws Exception {
        when(tarefaService.listar()).thenReturn(List.of(
                new TarefaResponse(1L, "Estudar testes", "Praticar MockMvc", false)));

        mockMvc.perform(get("/api/tarefas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Estudar testes"))
                .andExpect(jsonPath("$[0].descricao").value("Praticar MockMvc"))
                .andExpect(jsonPath("$[0].concluida").value(false));
    }

    @Test
    void givenDadosValidos_whenCadastrar_thenRetornarStatus201() throws Exception {
        when(tarefaService.cadastrar(any(TarefaRequest.class)))
                .thenReturn(new TarefaResponse(2L, "Nova tarefa", "Descricao", false));

        mockMvc.perform(post("/api/tarefas")
                        .contentType(APPLICATION_JSON)
                        .content("{\"titulo\":\"Nova tarefa\",\"descricao\":\"Descricao\",\"concluida\":false}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.titulo").value("Nova tarefa"))
                .andExpect(jsonPath("$.descricao").value("Descricao"))
                .andExpect(jsonPath("$.concluida").value(false));
    }

    @Test
    void givenTarefaInexistente_whenBuscarPorId_thenRetornarStatus404() throws Exception {
        when(tarefaService.buscarPorId(99L))
                .thenThrow(new TarefaNaoEncontradaException("Tarefa nao encontrada: 99"));

        mockMvc.perform(get("/api/tarefas/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("TAREFA_NAO_ENCONTRADA"))
                .andExpect(jsonPath("$.mensagem").value("Tarefa nao encontrada: 99"))
                .andExpect(jsonPath("$.path").value("/api/tarefas/99"));
    }
}