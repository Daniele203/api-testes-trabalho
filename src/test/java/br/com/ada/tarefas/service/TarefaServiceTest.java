package br.com.ada.tarefas.service;

import br.com.ada.tarefas.dto.TarefaRequest;
import br.com.ada.tarefas.dto.TarefaResponse;
import br.com.ada.tarefas.model.Tarefa;
import br.com.ada.tarefas.repository.TarefaRepository;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
}
