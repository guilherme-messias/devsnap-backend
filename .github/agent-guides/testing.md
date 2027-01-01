# Testes

- Cada service possui sua própria classe de teste, nomeada
  `<NomeDoService>Test`, no pacote correspondente. Testes unitários de use cases
  instanciam o use case com mocks Mockito; `ReflectionTestUtils` injeta os
  campos e valores de configuração quando necessário.
- Para regras de acesso, `SecurityConfigTest` configura `MockMvc` com
  `springSecurity()`, uma configuração de teste e controller de teste; verifique
  o comportamento HTTP.
- Testes que inicializam o contexto completo dependem do PostgreSQL e da
  configuração descrita nas [instruções do Copilot](../copilot-instructions.md), que também
  documenta os comandos para executar testes individuais e a suíte completa.
