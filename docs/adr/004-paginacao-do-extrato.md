# ADR-004: Paginação do extrato por cursor

**Status:** Aceito
**Data:** 12/12/2026

## Contexto
O extrato é a lista de partidas de uma conta. Ele cresce sem limite ao longo do tempo, a cada lançamento que movimenta a conta.
Se um lançamento novo entra enquanto o cliente navega pelo extrato, ele é incluído no topo da lista.
Com `OFFSET`, um lançamento novo faz um item se repetir (ou sumir) entre páginas, e páginas fundas ficam lentas, porque o banco lê e descarta tudo o que pula.

## Decisão
Paginação por cursor, com `criado_em` e `id` do último item da página:
- `criado_em` dá a ordem;
- `id` faz o desempate quando dois itens têm o mesmo horário (o UUID sozinho não tem ordem de tempo).

Ordenação decrescente (`criado_em DESC, id DESC`), do mais novo para o mais antigo. Página padrão de 20 itens, máximo de 100, para o cliente não pedir 1 milhão de uma vez.

O `criado_em` fica na tabela `lancamentos` e o `conta_id` em `partidas`, e um índice não junta colunas de duas tabelas. Por isso, o `criado_em` é **copiado** para `partidas`, gravado na mesma transação do lançamento. A desnormalização é segura porque lançamentos são imutáveis (o estorno será um lançamento novo): a cópia nunca diverge do original.

Índice composto: `partidas (conta_id, criado_em DESC, id DESC)`.

O cursor trafega na API como um **token opaco**: o texto `criadoEm|id` codificado em Base64 URL-safe, sem padding. O cliente recebe o `proximoCursor` pronto na resposta e o devolve como está, em `?cursor=`. A conversão entre token e `CursorExtrato` fica no adapter web (`CursorExtratoCodec`), porque é um detalhe do transporte HTTP; o caso de uso trabalha só com `CursorExtrato`. Token malformado retorna 400.

O token não é um mecanismo de segurança (Base64 não é criptografia): ele existe para que o formato interno do cursor não vire parte do contrato público e possa mudar sem quebrar clientes.

## Alternativas consideradas
- **Offset** (`LIMIT/OFFSET`, o `Pageable` do Spring): descartado porque o extrato recebe escritas constantes, cresce sem limite e não admite item repetido. Seria aceitável numa tela administrativa com volume pequeno.
- **Cursor com JOIN em `lancamentos`**, sem copiar o `criado_em`: descartado porque, sem índice composto possível, o banco ordenaria todas as partidas da conta a cada página.
- **Cursor em dois parâmetros visíveis** (`cursorCriadoEm` e `cursorId`): descartado porque expõe o formato interno como contrato público (mudar os campos quebraria os clientes), convida o cliente a montar cursores à mão e exige codificar caracteres como `:` e `+` na URL.

## Consequências
Ganhos:
- nenhum item repetido ou perdido entre páginas;
- desempenho estável em qualquer profundidade, porque o índice leva direto ao ponto.

Custos:
- não dá para pular para a página N, só avançar;
- sem total de itens;
- exige o índice composto e a coluna copiada (migration V3).