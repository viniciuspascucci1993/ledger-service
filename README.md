# Ledger Service

![CI](https://github.com/viniciuspascucci1993/ledger-service/actions/workflows/ci.yml/badge.svg)

Razão contábil de dupla entrada (double-entry ledger) com foco em consistência, idempotência e concorrência.

Em quase 10 anos trabalhando com sistemas do setor financeiro, vi o mesmo problema aparecer várias vezes: múltiplas requisições chegando ao mesmo tempo e o dinheiro sendo duplicado ou se perdendo. Fiz este projeto para estudar a fundo o que acontece por trás de um lançamento financeiro: como funcionam as partidas dobradas, como lidar com concorrência e como corrigir erros sem mexer nos lançamentos originais.

## Problema

Registrar dinheiro parece simples: é só somar no saldo. Na prática, se a rede cair no meio da requisição, o cliente não sabe se ela foi processada e tenta de novo, e no caso de um Pix no valor de R$ 100,00 acaba virando R$ 200,00 na conta de quem recebe.

Além disso, duas requisições iguais podem chegar ao mesmo tempo. As duas verificam se a chave já existe, as duas ouvem "não", porque nenhuma gravou ainda, e as duas registram o lançamento. A checagem existia, mas não adiantou.

E quando alguém pergunta "por que o saldo é esse?", um campo de saldo que é sobrescrito a cada operação não tem resposta: o valor anterior se perdeu. Pior se um erro for corrigido apagando o registro, porque aí some até a prova de que o erro aconteceu.

Este projeto trata cada um desses problemas:

- **Retry de rede:** toda escrita exige uma `Idempotency-Key`. Repetir a requisição devolve o resultado da primeira, sem duplicar.
- **Concorrência:** transações, constraints no banco e retentativa quando duas requisições colidem.
- **Auditoria:** partidas dobradas imutáveis, saldo calculado a partir delas e estorno em vez de apagar.

## Arquitetura
Optei pela arquitetura hexagonal porque ela encaixa bem nesse tipo de projeto: as regras de negócio (equilíbrio entre débitos e créditos, regras do estorno) ficam na camada de domínio, em Java puro, sem depender do Spring nem do banco. Os frameworks aparecem só nas pontas, nos adapters de entrada (REST, agendador) e de persistência (JPA).

Na prática, isso deixa os testes do domínio rápidos, sem subir o Spring, e permite testar os casos de uso com repositórios em memória no lugar do banco.

```mermaid
flowchart LR
    Cliente([Cliente HTTP]) --> Web[adapters/in/web<br/>Controllers REST]
    Cron([Agendador]) --> Job[adapters/in/scheduler<br/>Limpeza de chaves]

    subgraph Núcleo
        Web --> UC[application<br/>casos de uso + portas]
        Job --> UC
        UC --> Dom[domain<br/>Lancamento, Partida]
    end

    UC --> Pers[adapters/out/persistence<br/>JPA]
    Pers --> DB[(Postgres)]
```

## Decisões (ADRs)

- [ADR-001: Representação monetária](docs/adr/001-representacao-monetaria.md): valores em centavos (`long`), para evitar erro de arredondamento.
- [ADR-002: Idempotency-Key](docs/adr/002-idempotency-key.md): chaves de idempotência para replay em casos de retry de rede.
- [ADR-003: Saldo em Conta](docs/adr/003-saldo-da-conta.md): o saldo é calculado na consulta, somando as partidas sem que haja uma coluna de saldo que possa ficar inconsistente.
- [ADR-004: Paginação do extrato](docs/adr/004-paginacao-do-extrato.md): paginação por cursor em vez de OFFSET: mantém o desempenho constante e sem itens repetidos ou pulados quando entram lançamentos novos.
- [ADR-005: Estorno](docs/adr/005-estorno.md): estorno é um lançamento novo com as partidas invertidas, o original nunca é alterado ou apagado.

## API

| Método | Endpoint | O que faz |
|---|---|---|
| `POST` | `/v1/lancamentos` | Cria um lançamento (exige `Idempotency-Key`) |
| `GET` | `/v1/lancamentos/{id}` | Busca um lançamento |
| `POST` | `/v1/lancamentos/{id}/estorno` | Estorna um lançamento (exige `Idempotency-Key`) |
| `GET` | `/v1/contas/{contaId}/saldo` | Saldo da conta |
| `GET` | `/v1/contas/{contaId}/extrato` | Extrato paginado por cursor |

Erros seguem o padrão Problem Details (RFC 9457). A documentação interativa fica em `/swagger-ui.html` com a aplicação rodando.

## Como rodar

1. `docker compose up -d` (Postgres na porta **5439**)
2. `./mvnw spring-boot:run`
3. Abra `http://localhost:8080/swagger-ui.html`
4. Ou importe a collection do Postman: `docs/ledger-service.postman_collectionV5.json`

## Testes
São 93 testes, separados por camada, para que cada um verifique uma coisa só. Rodam com `./mvnw test` (precisa do Docker ligado).
- **Domínio:** JUnit puro, sem Spring. Garante as regras de negócio: equilíbrio entre débitos e créditos e as regras do estorno.
- **Casos de uso:** com repositórios em memória (fakes). Garante os fluxos de replay, conflito de chave, 404 e 422, sem banco.
- **Controllers:** `@WebMvcTest` + MockMvc. Garante os status HTTP, os headers e o formato dos erros (Problem Details).
- **Persistência:** Testcontainers com Postgres real. Garante que as queries e as migrations funcionam no banco de verdade.
- **Concorrência:** requisições simultâneas com a mesma chave. Garante que nenhum lançamento é duplicado.

## Trade-offs e próximos passos

O que um ledger de produção teria e este ainda não tem:

- **Autenticação:** hoje qualquer cliente pode chamar a API.
- **Tipos de conta:** contas de ativo, passivo, receita e despesa têm comportamentos diferentes no saldo. Aqui, todas são tratadas igual.
- **Saldo em contas muito movimentadas:** o saldo é a soma das partidas. Com milhões de partidas numa conta, a soma fica lenta. Um snapshot periódico do saldo por conta resolveria, somando só o que entrou depois dele.

Próximos passos: deploy com o Swagger público.

