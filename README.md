# BookStore API — testes automatizados

[![api-tests](https://github.com/diegorosah/bookStoreAPI/actions/workflows/api-tests.yml/badge.svg)](https://github.com/diegorosah/bookStoreAPI/actions/workflows/api-tests.yml)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![REST Assured](https://img.shields.io/badge/REST_Assured-5.5-2E7D32)
![Cucumber](https://img.shields.io/badge/Cucumber-BDD-23D96C?logo=cucumber&logoColor=white)
![License](https://img.shields.io/badge/license-MIT-green)

Testes de API para o módulo de contas da [BookStore API da ToolsQA](https://bookstore.toolsqa.com/swagger/), escritos em BDD (Gherkin em português) com REST Assured e validação de contrato por JSON Schema.

📊 **[Relatório da última execução](https://diegorosah.github.io/bookStoreAPI/)**, publicado automaticamente pelo CI.

## O que é testado

| Cenário | Tipo | Esperado |
|---|---|---|
| Criar usuário com credenciais válidas | positivo, contrato | 201 + corpo conforme o schema |
| Criar usuário com nome já existente | negativo | 406 `User exists!` |
| Criar usuário com senha fora da política (3 variações) | negativo | 400 com a regra de senha |
| Criar usuário com nome e senha vazios | negativo | 400 `UserName and Password required.` |
| Gerar token com credenciais válidas | positivo, contrato | 200 + token conforme o schema |
| Gerar token com senha errada | negativo | `status: Failed` e token nulo |
| Consultar dados com token | positivo | 200 com os dados do próprio usuário |
| Consultar dados sem token | segurança | 401 `User not authorized!` |
| Excluir usuário | positivo | 204, e o usuário deixa de existir |

São 11 execuções no total: o cenário de senha inválida é um *Scenario Outline* com 4 exemplos. Os cenários ficam em [`gestao-de-usuarios.feature`](src/test/resources/features/gestao-de-usuarios.feature) e têm tags (`@smoke`, `@negativo`, `@contrato`, `@seguranca`) para rodar subconjuntos.

## Achados

Comportamentos da API que divergem do esperado para uma API REST. Os testes documentam o comportamento atual, para que qualquer mudança seja detectada.

1. **Falha de autenticação devolve 200.** `POST /Account/v1/GenerateToken` com senha errada responde `HTTP 200` com `"status": "Failed"` e `"token": null`. O esperado seria `401 Unauthorized`; quem consome a API precisa ler o corpo para saber que falhou.
2. **Usuário inexistente devolve 401.** Depois de excluir um usuário, `GET /Account/v1/User/{id}` responde `HTTP 401` com `"User not found!"`. O esperado seria `404 Not Found`, já que o token enviado é válido.

## Como o projeto está organizado

```
src/test/
├── java/
│   ├── client/AccountClient.java   # chamadas HTTP (REST Assured): base URI, headers, autenticação
│   ├── steps/UsuarioSteps.java     # steps em português e limpeza dos usuários criados
│   ├── support/TestData.java       # massa de teste única por execução
│   └── runner/BookstoreTest.java   # runner Cucumber + TestNG, gera relatórios HTML e JUnit
└── resources/
    ├── features/                   # cenários em Gherkin
    └── schemas/                    # contratos JSON Schema das respostas
```

Decisões de projeto:

- **Steps descrevem comportamento, o client cuida do HTTP.** Uma mudança de endpoint ou de header altera um só arquivo.
- **Massa de teste dinâmica.** Cada cenário cria o próprio usuário com nome e senha aleatórios, então os testes não dependem de dados pré-existentes nem uns dos outros.
- **Limpeza garantida.** Um hook `@After` exclui todo usuário criado, mesmo quando o cenário falha. Se a limpeza falhar, o problema é registrado no relatório sem mascarar o resultado do teste.
- **Contrato além do status.** As respostas de sucesso são validadas contra JSON Schemas, o que detecta campos removidos ou com tipo alterado.

## Integração contínua

O workflow [`api-tests.yml`](.github/workflows/api-tests.yml) roda a suíte:

- a cada push e pull request na `main`;
- toda segunda-feira, para detectar mudanças na API mesmo sem commits no projeto;
- sob demanda, pela aba Actions.

O resultado de cada cenário aparece no resumo da execução, e o relatório HTML do Cucumber é publicado no [GitHub Pages](https://diegorosah.github.io/bookStoreAPI/).

## Como rodar

Pré-requisitos: Java 21 e Maven 3.9+.

```bash
mvn test                                        # todos os cenários
mvn test -Dcucumber.filter.tags="@smoke"        # só os de smoke
mvn test -DbaseUri=https://outra-instancia.com  # apontar para outro ambiente
```

O relatório fica em `target/cucumber-report/index.html`.

## Licença

Distribuído sob a licença MIT. Veja [LICENSE](LICENSE).
