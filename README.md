# API de Tarefas - Projeto Final (Testes Automatizados I)

Aplicação **simples e funcional** de Gestão de Tarefas, com CRUD completo, Spring Boot e banco H2.

Projeto final da disciplina **Testes Automatizados I — ADA Tech (BE-JV-011)**. A API foi fornecida pelo professor, e a equipe implementou 12 testes automatizados para verificar seu comportamento, utilizando JUnit 5, Mockito, MockMvc e Spring Boot Test.

## Integrantes da equipe

- Alysson Victor Silva Farias de Souza
- Daniele Branco Nalifico
- Igor Thiago de Andrade Lima
- Larissa Roque Carvalho
- Raphael Nobre Brandao

## Tecnologias utilizadas

- Java 17 e Maven
- Spring Boot 3.5.7, Spring MVC e Spring Data JPA
- H2 (banco em memória)
- JUnit 5, Mockito, MockMvc e Spring Boot Test
- JaCoCo 0.8.13 (cobertura de código)
- Postman (exploração manual da API)

## 1. Pré-requisitos

- Java 17
- Maven 3.9+
- IntelliJ IDEA (ou outra IDE Java)
- Postman (opcional, para explorar a API)

Não é necessário instalar H2, Docker ou PostgreSQL.

**Atenção ao IntelliJ IDEA:** em `File > Project Structure`, selecione **JDK 17** como SDK do projeto. Confirme também que o Maven está a utilizar um JDK compatível (17 ou superior) e que o projeto está configurado para compilar em Java 17.

Verifique a versão do Java no terminal:

```bash
java -version
```

## 2. Iniciar a aplicação

1. Abra esta pasta como projeto Maven na IDE.
2. Aguarde o download das dependências (é necessária ligação à internet na primeira vez).
3. Execute o comando abaixo no terminal, dentro da pasta que contém o `pom.xml`:

```bash
mvn spring-boot:run
```

A aplicação usa a porta **8095**.

Endpoint inicial: http://localhost:8095/api/tarefas

Uma listagem vazia (`[]`) é normal quando ainda não foram cadastradas tarefas.

### Configuração do H2 (opcional)

- Console: http://localhost:8095/h2-console
- JDBC URL: `jdbc:h2:mem:tarefasdb`
- Usuário: `sa`
- Senha: deixe em branco

Os dados ficam **em memória** e são reiniciados ao parar a aplicação.

## 3. Importar a coleção Postman

1. Abra o Postman.
2. Clique em **Import**.
3. Selecione o arquivo `postman/API_Tarefas.postman_collection.json`.
4. Abra a coleção **API de Tarefas - Projeto Final**.
5. A variável `baseUrl` está configurada para `http://localhost:8095`.
6. Comece por **2. Cadastrar tarefa**, depois explore as outras requisições.
7. Se o ID da tarefa criada for diferente de `1`, atualize a variável `tarefaId` na coleção.

Exemplo de corpo JSON:

```json
{
  "titulo": "Estudar JUnit",
  "descricao": "Resolver exercicios da aula",
  "concluida": false
}
```

### Endpoints

| Método | Rota                | O que faz       | Status de sucesso |
| ------ | ------------------- | --------------- | ----------------- |
| GET    | `/api/tarefas`      | Lista todas     | 200               |
| GET    | `/api/tarefas/{id}` | Busca por ID    | 200               |
| POST   | `/api/tarefas`      | Cria tarefa     | 201               |
| PUT    | `/api/tarefas/{id}` | Atualiza tarefa | 200               |
| DELETE | `/api/tarefas/{id}` | Exclui tarefa   | 204               |

Outros casos: ID inexistente retorna **404**; título ou descrição nulos no cadastro/atualização retornam **400**.

### Contrato de entrada, saída e tratamento de erros

A API recebe um **`TarefaRequest`** nos endpoints POST e PUT, e devolve um **`TarefaResponse`** nos endpoints de consulta e cadastro/atualização. São DTOs simples (classes Java), não entidades JPA.

Fluxo de uma requisição:

```text
Cliente (JSON) -> Controller (TarefaRequest)
              -> Service (validação, conversão e regras)
              -> Repository (Tarefa Entity no H2)
              -> Service (converte Entity em TarefaResponse)
              -> Controller (responde TarefaResponse em JSON)
```

O `TarefaController` **não importa** `Tarefa` nem `TarefaRepository` e não realiza transformações. Toda conversão de Entity para Response está no `TarefaService`.

Um GET/POST/PUT com sucesso devolve apenas os campos `id`, `titulo`, `descricao` e `concluida` do DTO `TarefaResponse`.

Quando uma tarefa não existe, o `ApiExceptionHandler` devolve **HTTP 404** com um erro JSON padronizado, semelhante ao projeto da API de Produtos:

```json
{
  "codigo": "TAREFA_NAO_ENCONTRADA",
  "mensagem": "Tarefa nao encontrada: 999999",
  "timestamp": "2026-11-18T10:00:00Z",
  "path": "/api/tarefas/999999"
}
```

O `timestamp` acima é ilustrativo e será gerado no momento da requisição. Para campos nulos, a resposta usa código `DADOS_INVALIDOS` e HTTP 400. Para JSON inválido, usa `JSON_INVALIDO` e HTTP 400. Não existem integrações externas, autenticação, frontend, Micrometer ou Health.

A coleção Postman é utilizada para exploração manual dos endpoints e não substitui os testes automatizados em Java.

## 4. Executar os testes

Dentro da pasta que contém o `pom.xml`:

```bash
mvn test
```

Foram implementados **12 testes**, distribuídos igualmente entre as quatro categorias do enunciado.

### 4.1. Cenários implementados

| Classe                 | Cenário                   | Verificação esperada                               |
| ---------------------- | ------------------------- | -------------------------------------------------- |
| `TarefaTest`           | Criar com título nulo     | `IllegalArgumentException` e mensagem esperada     |
| `TarefaTest`           | Criar com descrição nula  | `IllegalArgumentException` e mensagem esperada     |
| `TarefaTest`           | Criar com dados válidos   | Campos corretos e ID nulo antes da persistência    |
| `TarefaServiceTest`    | Cadastrar tarefa          | Chamada a `save()`, dados capturados e DTO correto |
| `TarefaServiceTest`    | Buscar ID existente       | DTO com os dados esperados                         |
| `TarefaServiceTest`    | Buscar ID inexistente     | `TarefaNaoEncontradaException`                     |
| `TarefaControllerTest` | Listar tarefas            | HTTP 200 e conteúdo JSON                           |
| `TarefaControllerTest` | Cadastrar tarefa          | HTTP 201 e conteúdo JSON                           |
| `TarefaControllerTest` | Buscar tarefa inexistente | HTTP 404 e erro JSON padronizado                   |
| `TarefaIntegracaoTest` | Cadastrar por POST        | HTTP 201 e persistência no H2                      |
| `TarefaIntegracaoTest` | Listar por GET            | HTTP 200, conteúdo JSON e quantidade no H2         |
| `TarefaIntegracaoTest` | Atualizar por PUT         | HTTP 200 e alterações persistidas no H2            |

Os testes de integração utilizam o banco separado `tarefas_testes` e limpam os registros antes de cada teste com `@BeforeEach`, evitando dependência da ordem de execução.

### 4.2. Executar classes individualmente

```bash
mvn -Dtest=TarefaTest test
mvn -Dtest=TarefaServiceTest test
mvn -Dtest=TarefaControllerTest test
mvn -Dtest=TarefaIntegracaoTest test
```

No VS Code, com o Extension Pack for Java instalado, também é possível abrir a aba Testing e executar os testes pelo botão Run Tests. A aplicação não precisa estar previamente iniciada para os testes automatizados.

### 4.3. Resultado registrado

| Categoria  | Executados | Falhas | Erros | Ignorados |
| ---------- | ---------: | -----: | ----: | --------: |
| Entidade   |          3 |      0 |     0 |         0 |
| Service    |          3 |      0 |     0 |         0 |
| Controller |          3 |      0 |     0 |         0 |
| Integração |          3 |      0 |     0 |         0 |
| **Total**  |     **12** |  **0** | **0** |     **0** |

Resultado dos relatórios Surefire presentes na versão analisada. Para confirmar os resultados após alterações, execute `mvn clean test`.

### 4.4. Relatório de cobertura — JaCoCo

O plugin JaCoCo já está configurado no `pom.xml` para gerar o relatório na fase `test` do Maven.

```bash
mvn clean test
```

Abra `target/site/jacoco/index.html` no navegador. No PowerShell, execute:

```powershell
Start-Process .\target\site\jacoco\index.html
```

Cobertura registrada no relatório enviado pela equipe:

| Indicador    |       Cobertura |
| ------------ | --------------: |
| Instruções   | 384/457 (84,0%) |
| Linhas       | 121/144 (84,0%) |
| Ramificações |      8/8 (100%) |
| Métodos      |   42/51 (82,4%) |
| Classes      |      9/9 (100%) |

A aprovação dos 12 testes não significa cobertura integral do código. Os percentuais podem mudar em novas execuções. Os relatórios de execução ficam em `target/surefire-reports/`.

### 4.5. Padrão Given-When-Then

- **Given:** preparar os dados e dependências.
- **When:** executar a operação testada.
- **Then:** verificar o resultado esperado.

O enunciado exige essa nomenclatura em todos os métodos de teste. As quatro classes de testes (entidade, Service, Controller e integração) seguem esse padrão.

Os três métodos de `TarefaServiceTest` são:

- `givenDadosValidos_whenCadastrar_thenSalvarERetornarResponse`
- `givenTarefaExistente_whenBuscarPorId_thenRetornarTarefa`
- `givenTarefaInexistente_whenBuscarPorId_thenLancarExcecao`

## 5. Diferença importante entre as partes

- **Classe Tarefa:** apenas JUnit, sem Spring e sem banco.
- **Service:** Mockito simula `TarefaRepository`; não deve acessar H2.
- **Controller:** Mockito simula `TarefaService`; MockMvc testa as respostas HTTP sem iniciar toda a aplicação.
- **Integração:** `@SpringBootTest`, MockMvc e H2 real em memória; não simular o repositório.

## 6. Estrutura principal

```
src/main/java/br/com/ada/tarefas/
  TarefasApplication.java
  controller/TarefaController.java
  dto/TarefaRequest.java
  dto/TarefaResponse.java
  service/TarefaService.java
  repository/TarefaRepository.java
  model/Tarefa.java
  exception/TarefaNaoEncontradaException.java
  exception/ApiExceptionHandler.java
  exception/ErroResponse.java
src/test/java/br/com/ada/tarefas/
  model/TarefaTest.java
  service/TarefaServiceTest.java
  controller/TarefaControllerTest.java
  integration/TarefaIntegracaoTest.java
```

## 7. Entrega e apresentação

Veja o documento `ENUNCIADO_Projeto_Final_Testes_Automatizados_I.pdf` incluído no projeto.

Apresentação: **30/11/2026**, de **15 a 20 minutos por equipe**. Todos os integrantes devem participar, demonstrar a execução dos testes e explicar os cenários, as ferramentas utilizadas e a diferença entre testes unitários e de integração. O relatório JaCoCo pode ser apresentado como complemento.
