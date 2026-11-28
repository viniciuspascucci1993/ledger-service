# ADR-002: Idempotência na criação de lançamentos

## Status

Aceita

## Contexto
Hoje se o cliente mandar o mesmo `POST /v1/lancamentos` duas vezes ( por timeout, retry automático ou clique duplo ) o ledger cria dois lançamentos , em um Ledger isso é grave pois é dinheiro contado em dobro
o saldo fica errado.

## Decisão
O cliente manda o header `Idempotency-Key` com um valor único ( UUID ), ele se faz ser obrigatório, sem ele seria devolvido um status 400 ( Bad Request ).
As chaves serão armazenadas em uma tabela própria do Postgres chamada de `idempotency_keys` cujo objetivo é ser gravada na mesma transação do lançamento.
Cada linha guarda a chave o hash 'SHA-256' do corpo, o id do lançamento criado e a data de criação.
As Três respostas:
  - chave nova = cria o lançamento e guarda a chave;
  - mesma chave + mesmo corpo ( hash igual ) = devolve o mesmo lançamento original ( 201 ), mesmo corpo e mesmo Location sem criar nada;
  - mesma chave + corpo diferente ( hash diferente ) = erro ( 422 );
A chave vale por um prazo de 24 horas , após esse período será apagada

## Alternativas consideradas

### Tabela no Postgres, na mesma transação do lançamento (escolhida)

Postgres na mesma transação:
- Prós:
  - atomicidade ( ou a chave e o lançamento existe ou nenhum - tudo ou nada), o UNIQUE resolve a corrida entre duas requisições
    iguais não precisam de outra infraestrutura
- Contras:
  a tabela em dado momento pode se tornar muito grande, devido a isso usamos um prazo de 24 horas para a limpeza

### Redis

- Prós:
  - rápido, tem expiração automática ( TTL )
- Contras:
  - Não participa das transações do postgres , caso o lançamento falhe depois de gravar a chave ou o contrário, ambos ficam inconsistentes.

### HashMap
-  HashMap em memória: some no reinício e não é compartilhado entre instâncias 

### Header opcional

- Prós:
  - mais fácil para o cliente
- Contras:
  - Quem esquece o header fica sem proteção contra duplicidade. Em um Ledger isso não é aceitável

## Consequências
O cliente passa a gerar uma chave única por operação e o mesmo reusa para fins de retry.
Quando houver uma falha de validação 422 ( desequilíbrio ) não é gravado a chave , nesse caso a transação inteira faz rollback automático, assim o cliente pode corrigir o corpo e tentar novamente com a mesma chave
Após um prazo de 24 horas a chave some, se houver um retry tão tardio criaria um lançamento novo. É um risco aceito
Corrida: Se duas requisições iguais chegarem juntas , a segunda vai bater no UNIQUE e o mesmo será feito rollback , e responderia com o resultado da primeira