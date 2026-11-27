package br.com.ada.tarefas.integration;

import br.com.ada.tarefas.model.Tarefa;
import br.com.ada.tarefas.repository.TarefaRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class TarefaIntegracaoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TarefaRepository tarefaRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void limparDados() {
        tarefaRepository.deleteAll();
    }

    @Test
    void givenDadosValidos_whenCadastrarPorPost_thenPersistirNoH2() throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/tarefas")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "titulo": "Estudar integração",
                            "descricao": "Testar todas as camadas",
                            "concluida": false
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Estudar integração"))
                .andExpect(jsonPath("$.descricao").value("Testar todas as camadas"))
                .andExpect(jsonPath("$.concluida").value(false))
                .andReturn();

        JsonNode resposta = objectMapper.readTree(resultado.getResponse().getContentAsString());
        Long id = resposta.get("id").asLong();

        Tarefa tarefaPersistida = tarefaRepository.findById(id).orElseThrow();
        assertEquals("Estudar integração", tarefaPersistida.getTitulo());
        assertEquals("Testar todas as camadas", tarefaPersistida.getDescricao());
        assertFalse(tarefaPersistida.isConcluida());
    }

    @Test
    void givenTarefaNoH2_whenConsultarPorGet_thenRetornarConteudo() throws Exception {
        tarefaRepository.saveAndFlush(new Tarefa("Revisar código", "Executar os testes", true));

        mockMvc.perform(get("/api/tarefas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Revisar código"))
                .andExpect(jsonPath("$[0].descricao").value("Executar os testes"))
                .andExpect(jsonPath("$[0].concluida").value(true));

        assertEquals(1, tarefaRepository.count());
    }

    @Test
    void givenTarefaExistente_whenAtualizarPorPut_thenPersistirAlteracaoNoH2() throws Exception {
        Tarefa tarefaExistente = tarefaRepository.saveAndFlush(
                new Tarefa("Título antigo", "Descrição antiga", false));

        mockMvc.perform(put("/api/tarefas/{id}", tarefaExistente.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "titulo": "Título atualizado",
                            "descricao": "Descrição atualizada",
                            "concluida": true
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Título atualizado"))
                .andExpect(jsonPath("$.descricao").value("Descrição atualizada"))
                .andExpect(jsonPath("$.concluida").value(true));

        Tarefa tarefaAtualizada = tarefaRepository.findById(tarefaExistente.getId()).orElseThrow();
        assertEquals("Título atualizado", tarefaAtualizada.getTitulo());
        assertEquals("Descrição atualizada", tarefaAtualizada.getDescricao());
        assertTrue(tarefaAtualizada.isConcluida());
    }
}