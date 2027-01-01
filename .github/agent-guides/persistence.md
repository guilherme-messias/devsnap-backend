# Persistência

- Repositórios em `repository` estendem `JpaRepository<Entidade, UUID>` e
  declaram métodos derivados para consultas específicas. Entidades `*Entity`
  ficam na raiz do módulo; enums ficam em `enums` e são persistidos como string.
- As entidades usam `@Entity`, `@Table`, Lombok `@Data` e `@NoArgsConstructor`,
  IDs com `GenerationType.UUID` e timestamps Hibernate quando aplicável.
  Tabelas e colunas SQL usam snake_case; preserve os mapeamentos existentes,
  como `hashedRefreshToken`/`hashed_refresh_token` e `ai_status`/`ai_status`.
- Mudanças de esquema exigem uma nova migration SQL Flyway em
  `src/main/resources/db/migration`, nomeada `V<número>__<descrição>.sql`;
  mantenha sincronizados os mapeamentos JPA, enums e restrições do banco, sem
  alterar migrations já aplicadas. Isso inclui `episodes.status` e
  `focus_sessions.ai_status`.
- Atenção à implementação atual de stacks: o use case consulta nomes por usuário,
  mas a migration `V5` e a entidade definem unicidade global para `name`. Preserve
  essa distinção ao trabalhar nessa funcionalidade; não suponha que as duas regras
  sejam equivalentes.
