# ADR-003: Saldo da conta

## Status

Aceita

## Contexto

Hoje o ledger representa as contas só pelo UUID, sem tipo (ativo, passivo,
receita, despesa). Isso é um problema para o saldo: o lado que aumenta o saldo
depende do tipo da conta. No Caixa (ativo), débito aumenta; na Receita de
vendas, crédito aumenta. Sem saber o tipo, um número só de "saldo" é ambíguo.

## Decisão

O endpoint `GET /v1/contas/{id}/saldo` devolve os dois totais e o saldo:
`totalDebitosEmCentavos`, `totalCreditosEmCentavos` e `saldoEmCentavos`.

Convenção: `saldoEmCentavos = débitos − créditos`. Positivo significa saldo
devedor; negativo, saldo credor. Quem usa a API interpreta conforme o tipo da
conta, que ele conhece.

Conta sem partidas não é erro: devolve os três valores zerados (200).

## Alternativas consideradas

### Totais + saldo por convenção (escolhida)

- Prós:
  - Simples, sem mudar o modelo atual
  - O cliente recebe os totais e pode interpretar qualquer tipo de conta
- Contras:
  - O cliente precisa saber o tipo da conta para interpretar o saldo

### Só o saldo (débitos − créditos)

- Prós:
  - Resposta mínima, um número só
- Contras:
  - O cliente perde os totais
  - Contas credoras aparecem negativas (uma receita de 5000 vira −5000), o que confunde

### Tipo de conta (plano de contas)

- Prós:
  - O modelo correto contabilmente: cada conta tem natureza, e o saldo sai
    certo para cada uma
- Contras:
  - Mudança grande: tabela de contas, migration, endpoint de cadastro e
    validação de que toda partida aponta para uma conta existente

## Consequências

- Para ativo e despesa, o cliente usa `saldoEmCentavos` como está; para
  passivo, patrimônio e receita, inverte o sinal (créditos − débitos).
- Conta sem movimento devolve zeros.
- O plano de contas fica como evolução futura; quando for feito, um novo ADR
  substitui este.