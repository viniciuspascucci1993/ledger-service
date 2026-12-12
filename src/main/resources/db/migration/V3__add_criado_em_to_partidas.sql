-- 1. Adiciona a coluna, aceitando nulo (as partidas existentes ainda não têm valor)
ALTER TABLE partidas ADD COLUMN criado_em TIMESTAMPTZ;

-- 2. Preenche cada partida existente com o criado_em do seu lançamento
UPDATE partidas p SET criado_em = l.criado_em FROM lancamentos l WHERE p.lancamento_id = l.id;

-- 3a. Agora que todas têm valor, torna a coluna obrigatória
ALTER TABLE partidas ALTER COLUMN criado_em SET NOT NULL;

-- 3b. Índice do extrato: filtra pela conta, ordena por data e desempata pelo id
CREATE INDEX idx_partidas_conta_extrato ON partidas (conta_id, criado_em DESC, id DESC);