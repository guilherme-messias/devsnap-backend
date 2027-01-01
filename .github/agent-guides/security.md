# Autenticação e segurança

- `SecurityConfig` configura autenticação JWT stateless, desabilita CSRF e
  adiciona `SecurityFilter` antes de `UsernamePasswordAuthenticationFilter`.
- As rotas públicas são `/actuator/health`, `/auth/login`, `/auth/refresh-token`,
  `/register`, `/v3/api-docs/**`, `/swagger-ui/**` e `/swagger-ui.html`.
  `/auth/logout` e as demais rotas exigem autenticação.
- `TokenService` gera tokens com issuer `devsnap` e subject UUID. O filtro
  valida tokens do tipo `access`, carrega o usuário e o coloca no contexto como
  principal; refresh tokens são validados separadamente com o tipo `refresh`.
- Senhas usam `BCryptPasswordEncoder`. Login salva o hash SHA-256 do refresh
  token em `UserEntity.hashedRefreshToken`; refresh verifica e substitui esse
  hash, e logout o remove. Expirações de JWT são em segundos.
- Cada service possui sua própria classe de teste, nomeada
  `<NomeDoService>Test`. Mantenha os testes de controller e de regras de acesso
  nas respectivas classes de teste.
