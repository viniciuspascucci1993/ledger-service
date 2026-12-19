# ADR-005: Estorno de lançamento

**Status:** Aceito
**Data:** 19/12/2026

## Contexto
Lançamentos são imutáveis: depois de criados, não são alterados nem apagados. Mas lançamentos errados acontecem, e o efeito deles no saldo precisa ser desfeito.
Apagar ou alterar o original apagaria o histórico: ninguém saberia que o lançamento existiu nem o que foi corrigido. Além disso, quebraria a imutabilidade em que o ADR-004 se apoia para copiar o `criado_em` para as partidas.

## Decisão
O estorno é um lançamento novo, com uma partida para cada partida do original: mesma conta, mesmo valor e tipo invertido (débito vira crédito e crédito vira débito). Assim, ele anula o efeito do original no saldo e continua equilibrado.

A ligação fica numa coluna do próprio lançamento, uma FK que aponta para a mesma tabela (autorreferência):
`ALTER TABLE lancamentos ADD COLUMN estorno_de UUID NULL REFERENCES lancamentos (id);`
- Lançamento normal: `estorno_de` nulo. Estorno: `estorno_de` com o id do original.
- `UNIQUE` em `estorno_de`: só pode existir uma linha com `estorno_de = L1`. O Postgres permite vários `NULL` numa coluna `UNIQUE`, então os lançamentos normais não conflitam entre si.

Regras (violação → 422):
- **Um lançamento só pode ser estornado uma vez:** se já existe uma linha com `estorno_de` igual ao alvo, recusa.
- **Um estorno não pode ser estornado:** se o `estorno_de` do próprio alvo não é nulo, ele é um estorno, e recusa. Se o lançamento era válido afinal, cria-se um lançamento novo.

As regras ficam em duas camadas: o caso de uso verifica antes e devolve um 422 claro; o `UNIQUE` no banco garante a primeira regra mesmo quando duas requisições chegam ao mesmo tempo e ambas passam pela verificação.

Endpoint: `POST /v1/lancamentos/{lancamentoId}/estorno`, sem corpo (as partidas vêm do original), com o header `Idempotency-Key` obrigatório, como em todo `POST` do ledger. A chave protege contra o reenvio da mesma requisição; a regra de estorno único protege contra requisições diferentes. Responde 201 com o lançamento de estorno criado.

## Alternativas consideradas
- **Apagar ou alterar o lançamento original:** descartado porque perde o histórico e a auditoria, e quebra a imutabilidade.
- **Tabela de estornos separada, fora das partidas:** descartado porque o saldo e o extrato somam só as partidas e não enxergariam o estorno; toda consulta de dinheiro teria que lembrar de subtrair os estornos.
- **Tabela auxiliar de ligação** (`estornos` com `lancamento_id` e `estorno_id`): funcionaria, mas a relação é 1 para 1, e uma coluna resolve sem mais uma tabela e sem JOIN extra.

## Consequências
Ganhos:
- Auditoria completa: o original e o estorno ficam registrados, com a ligação entre eles. Se o original fosse apagado ou alterado, ninguém saberia o que aconteceu.
- Nem o saldo nem o extrato precisam mudar: o estorno é um lançamento com partidas como qualquer outro.
- Estorno duplicado impedido, inclusive em concorrência.

Custos:
- O extrato mostra duas linhas para um lançamento desfeito (o original e o estorno), o que pode confundir quem lê. Uma evolução possível é indicar no extrato quais linhas são estorno.
- Mais uma migration (V4), com a coluna `estorno_de` e a constraint `UNIQUE`.