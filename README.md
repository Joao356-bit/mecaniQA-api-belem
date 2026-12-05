# mecaniQA-api

Repositório da API da empresa fictícia mecaniQA na disciplina de Desenvolvimento Web Orientado a Objetos na Unex.

## OAT 4 — Migração para Spring Data JPA com IA Generativa

A persistência em memória (repositórios Singleton com `getInstance()`) foi migrada para **MySQL com Spring Data JPA / Hibernate**. Todo o ciclo de vida dos objetos passou a ser gerenciado pelo **Container IoC do Spring Boot**, e os erros são tratados por um **`@RestControllerAdvice`** global. Os endpoints e os formatos de JSON das versões anteriores foram preservados.

### Arquitetura

```
Controller (@RestController) ──DTO──> Service (@Service, @Transactional) ──> Repository (@Repository, JpaRepository) ──> MySQL
                     └── Mapper de DTO (@Component)        exceções ──> GlobalExceptionHandler (@RestControllerAdvice)
```

| Pacote | Conteúdo |
| :--- | :--- |
| `model` | Entidades JPA: `Peca`, `Servico`, `OrdemServico`, `PedidoPecas`, `ItemPedidoPecas` |
| `repository` | Interfaces `@Repository` que estendem `JpaRepository<T, Long>` (derived queries e `@Query` JPQL) |
| `service` | Regras de negócio e validações, com `@Transactional` nas escritas e `@Transactional(readOnly = true)` nas leituras |
| `mapper` | Conversão entidade ↔ DTO (`@Component`) |
| `controller` | Endpoints REST, sem try/catch |
| `exception` | Exceções customizadas + `GlobalExceptionHandler` |
| `dto` / `request` | Objetos de entrada e saída da API |

### Mapeamento objeto-relacional

| Entidade | Tabela | Relacionamentos |
| :--- | :--- | :--- |
| `Peca` | `peca` | inversa de `OrdemServico.pecas` e de `ItemPedidoPecas.peca` |
| `Servico` | `servico` | inversa de `OrdemServico.servicos` |
| `OrdemServico` | `ordem_servico` | `@ManyToMany` com `Peca` (`ordem_servico_peca`) e com `Servico` (`ordem_servico_servico`) |
| `PedidoPecas` | `pedido_pecas` | `@OneToMany` com `ItemPedidoPecas` (cascade + orphanRemoval) |
| `ItemPedidoPecas` | `item_pedido_pecas` | `@ManyToOne` com `PedidoPecas` e com `Peca` (`@JoinColumn`) |

As tabelas são criadas pelo Hibernate (`spring.jpa.hibernate.ddl-auto=update`).

### Como executar

```bash
docker compose up -d     # MySQL 8.4 na porta 3306 (usuário root / senha root)
./gradlew bootRun        # API em http://localhost:8080
./gradlew test           # testes usam H2 em memória, sem precisar do MySQL
```

Sem Docker, basta um MySQL local: o banco `mecaniqa` é criado automaticamente. Para mudar a conexão, use as variáveis de ambiente `DB_URL`, `DB_USUARIO` e `DB_SENHA`.

A coleção [`postman/MecaniQA-Belem-API.postman_collection.json`](postman/MecaniQA-Belem-API.postman_collection.json) tem todas as requisições, inclusive os casos de erro.

### Endpoints

| Recurso | Rotas |
| :--- | :--- |
| Peças | `POST /api/pecas` · `GET /api/pecas[?categoria=]` · `GET /api/pecas/{codigo}` · `PUT /api/pecas/{codigo}` · `DELETE /api/pecas/{codigo}` |
| Serviços | `POST /api/servicos` · `GET /api/servicos[?nome=]` · `GET /api/servicos/{codigo}` · `PUT /api/servicos/{codigo}` · `DELETE /api/servicos/{codigo}` |
| Ordens de serviço | `POST /api/ordens-servico` · `GET /api/ordens-servico[?status=]` · `GET /api/ordens-servico/{codigo}` · `PUT /api/ordens-servico/{codigo}/status?status=` · `DELETE /api/ordens-servico/{codigo}` |
| Pedidos de peças | `POST /api/pedidos-pecas` · `GET /api/pedidos-pecas[?status=]` · `GET /api/pedidos-pecas/{codigo}` · `PUT /api/pedidos-pecas/{codigo}/status?status=` · `POST /api/pedidos-pecas/{codigo}/itens` · `DELETE /api/pedidos-pecas/{codigo}` |

### Status HTTP

| Situação | Status | Exceção |
| :--- | :--- | :--- |
| Criado / sucesso / excluído | 201 / 200 / 204 | — |
| Dados inválidos, JSON malformado, parâmetro inválido | 400 | `DadosInvalidosException` e exceções do Spring MVC |
| Registro inexistente | 404 | `PecaNaoEncontradaException`, `ServicoNaoEncontradoException`, `OrdemServicoNaoEncontradaException`, `PedidoPecasNaoEncontradoException` |
| Código de barras repetido / registro em uso | 409 | `CodigoBarrasDuplicadoException`, `RecursoEmUsoException` |
| Falha no banco | 500 | `DataAccessException` |

### O que foi removido na migração

- Repositórios Singleton com `getInstance()` e listas em memória.
- Instanciações manuais com `new` de repositórios, services e mappers, e Mappers estáticos.
- Blocos `try/catch` e `if (... == null) return notFound()` nos Controllers.

### Processo de migração com IA Generativa

A migração foi conduzida com IA Generativa (Claude, da Anthropic), seguindo as etapas sugeridas na OAT: plano de migração, dependências e `application.properties`, mapeamento das entidades, repositórios Spring Data JPA, injeção de dependências com `@Transactional` e tratamento global de exceções. O papel da equipe foi fornecer o contexto do projeto, revisar o código gerado e validar cada etapa. A validação final executou 47 requisições contra o MySQL (CRUD das quatro entidades e todos os casos de erro) e conferiu os dados gravados nas tabelas.
