-- Foto de perfil do WhatsApp do contato, guardada para não consultar a Z-API a cada abertura do chat.
ALTER TABLE destinatario ADD COLUMN foto_url VARCHAR(1000);
ALTER TABLE destinatario ADD COLUMN foto_atualizada_em TIMESTAMP WITH TIME ZONE;
