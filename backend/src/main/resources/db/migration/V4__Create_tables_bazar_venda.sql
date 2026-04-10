CREATE TABLE evento_bazar (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    data_inicio TIMESTAMP NOT NULL,
    data_fim TIMESTAMP,
    local VARCHAR(255),
    status VARCHAR(20) NOT NULL DEFAULT 'AGENDADO'
);

CREATE TABLE venda (
    id BIGSERIAL PRIMARY KEY,
    data_hora TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    valor_total NUMERIC(19, 2) NOT NULL,
    forma_pagamento VARCHAR(20) NOT NULL,
    evento_id BIGINT NOT NULL,
    CONSTRAINT fk_venda_evento FOREIGN KEY (evento_id) REFERENCES evento_bazar(id)
);

CREATE TABLE item_venda (
    id BIGSERIAL PRIMARY KEY,
    venda_id BIGINT NOT NULL,
    produto_artesanato_id BIGINT NOT NULL,
    quantidade_vendida INTEGER NOT NULL,
    preco_praticado NUMERIC(19, 2) NOT NULL,
    CONSTRAINT fk_item_venda_venda FOREIGN KEY (venda_id) REFERENCES venda(id),
    CONSTRAINT fk_item_venda_artesanato FOREIGN KEY (produto_artesanato_id) REFERENCES artesanato(id)
);
