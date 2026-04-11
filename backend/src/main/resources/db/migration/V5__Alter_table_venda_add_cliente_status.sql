ALTER TABLE venda ADD (nome_cliente VARCHAR2(255));
ALTER TABLE venda ADD (status_pagamento VARCHAR2(20) DEFAULT 'PAGO' NOT NULL);
