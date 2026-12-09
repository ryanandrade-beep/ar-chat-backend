-- Departamento ativo pode ficar fora do menu da URA (recebe só transferências e escolha manual).
ALTER TABLE departamento ADD COLUMN na_ura BOOLEAN NOT NULL DEFAULT TRUE;
