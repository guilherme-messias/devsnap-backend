# Controllers e casos de uso

- `users`, `auth` e `stacks` mostram o fluxo completo; `episodes` e
  `focus_sessions` atualmente contêm entidades e enums.
- Controllers ficam em `controllers`, recebem records de `dtos/request` com
  `@Valid @RequestBody`, delegam a operação a um use case e retornam
  `ResponseEntity` com o status e o DTO apropriados. Operações de criação
  existentes retornam `201`; logout retorna `204`.
- Para operações vinculadas ao usuário autenticado, siga o exemplo de
  `StackController`, que recebe `@AuthenticationPrincipal UserEntity` e o
  encaminha ao use case. O logout existente recebe `Authentication`.
- Implemente cada operação em uma classe `*UseCase` em `services`, anotada com
  `@Service` e com entrada pública `execute(...)`. Os exemplos existentes usam
  `@Autowired` em campos, `@Slf4j` para registrar etapas e constroem a resposta
  após executar regras de negócio e persistência.
- Separe records de entrada e saída em `dtos/request` e `dtos/response`;
  use validações Jakarta com mensagens nos campos de entrada. DTOs devem conter
  apenas os parâmetros do record, sem métodos ou lógica no corpo. Não crie
  DTOs de request ou response sem campos: quando não houver dados a receber ou
  retornar, não use DTO para essa entrada ou saída. Monte respostas explícitas
  nos use cases, incluindo DTOs resumidos para dados relacionados, em vez de
  retornar entidades JPA diretamente.
- Coloque exceções de domínio em `exceptions` e seus mapeamentos em
  `ExceptionHandlerController`: erros de validação são um mapa campo/mensagem;
  os erros de domínio existentes usam `ProblemDetail` com status e título.
