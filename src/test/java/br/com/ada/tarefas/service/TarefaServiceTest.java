package br.com.ada.tarefas.service;

 

import br.com.ada.tarefas.dto.TarefaRequest;

import br.com.ada.tarefas.dto.TarefaResponse;

import br.com.ada.tarefas.exception.TarefaNaoEncontradaException;

import br.com.ada.tarefas.model.Tarefa;

import br.com.ada.tarefas.repository.TarefaRepository;

import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;

import org.mockito.InjectMocks;

import org.mockito.Mock;

import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.util.ReflectionTestUtils;

 

import java.util.Optional;

 

import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.verify;

import static org.mockito.Mockito.when;

 

@ExtendWith(MockitoExtension.class)

public class TarefaServiceTest {

 

    // Simula o Repository. Nenhum banco H2 e iniciado.

    @Mock

    private TarefaRepository tarefaRepository;

 

    // Cria o Service com o Repository simulado.

    @InjectMocks

    private TarefaService tarefaService;

 

    // TODO: Criar de 2 a 3 testes do Service.

    // Sugestoes: cadastrar; buscarPorId existente; buscarPorId inexistente.

    //

    // Dicas para iniciantes:

    // - Para cadastrar, crie um TarefaRequest e simule save() devolvendo uma Tarefa.

    // - Para buscar, simule findById() devolvendo Optional.of(tarefa) ou Optional.empty().

    // - O Service devolve TarefaResponse (DTO), nao a Entity do Repository.

    // - Verifique o TarefaResponse com assertEquals(), ou a chamada com verify().

    // - Nunca use @SpringBootTest nesta parte.

 

    @Test

    void cadastrar_deveSalvarERetornarResponse() {

        TarefaRequest request = new TarefaRequest(

                "Estudar",

                "Estudar testes automatizados",

                false

        );

 

        Tarefa tarefaSalva = new Tarefa(

                "Estudar",

                "Estudar testes automatizados",

                false

        );

        ReflectionTestUtils.setField(tarefaSalva, "id", 1L);

 

        when(tarefaRepository.save(any(Tarefa.class))).thenReturn(tarefaSalva);

 

        TarefaResponse response = tarefaService.cadastrar(request);

 

        ArgumentCaptor<Tarefa> captor = ArgumentCaptor.forClass(Tarefa.class);

        verify(tarefaRepository).save(captor.capture());

 

        Tarefa tarefaRecebida = captor.getValue();

        assertEquals("Estudar", tarefaRecebida.getTitulo());

        assertEquals("Estudar testes automatizados", tarefaRecebida.getDescricao());

        assertEquals(false, tarefaRecebida.isConcluida());

 

        assertEquals(1L, response.getId());

        assertEquals("Estudar", response.getTitulo());

        assertEquals("Estudar testes automatizados", response.getDescricao());

        assertEquals(false, response.isConcluida());

    }

 

    @Test

    void buscarPorId_deveRetornarTarefaExistente() {

        Tarefa tarefa = new Tarefa(

                "Estudar",

                "Estudar testes automatizados",

                false

        );

        ReflectionTestUtils.setField(tarefa, "id", 1L);

 

        when(tarefaRepository.findById(1L)).thenReturn(Optional.of(tarefa));

 

        TarefaResponse response = tarefaService.buscarPorId(1L);

 

        assertEquals(1L, response.getId());

        assertEquals("Estudar", response.getTitulo());

        assertEquals("Estudar testes automatizados", response.getDescricao());

        assertEquals(false, response.isConcluida());

    }

 

    @Test

    void buscarPorId_deveLancarExcecaoQuandoNaoEncontrada() {

        when(tarefaRepository.findById(99L)).thenReturn(Optional.empty());

 

        assertThrows(

                TarefaNaoEncontradaException.class,

                () -> tarefaService.buscarPorId(99L)

        );

    }

}