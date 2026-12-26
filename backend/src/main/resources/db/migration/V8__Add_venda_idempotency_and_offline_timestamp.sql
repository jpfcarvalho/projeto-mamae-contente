ALTER TABLE venda ADD client_request_id VARCHAR2(36 CHAR);
ALTER TABLE venda ADD data_venda_cliente TIMESTAMP;
ALTER TABLE venda ADD CONSTRAINT uk_venda_client_request_id UNIQUE (client_request_id);
