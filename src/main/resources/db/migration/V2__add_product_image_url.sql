-- Migracao V2: Adiciona URL de imagem aos produtos
-- SQL padrao compativel com PostgreSQL 16

ALTER TABLE products
    ADD COLUMN IF NOT EXISTS image_url VARCHAR(500);
