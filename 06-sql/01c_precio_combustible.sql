-- =====================================================================
-- 01c_precio_combustible.sql   Usuario COMB_OWNER
-- Tabla 20: precios del combustible (subvencionado e internacional) con vigencia.
-- Va despues de 01_estructura.sql. Los precios se cargan en 05b (necesitan 02_datos).
-- =====================================================================
CREATE TABLE Precio_Combustible (
    id_precio            NUMBER GENERATED ALWAYS AS IDENTITY,
    id_tipo_combustible  NUMBER NOT NULL,
    tipo_precio          VARCHAR2(20) NOT NULL,
    precio_litro         NUMBER(10,2) NOT NULL,   -- por litro (por m3 en GNV)
    vigente_desde        DATE NOT NULL,
    vigente_hasta        DATE,                    -- NULL = vigente actualmente
    CONSTRAINT pk_precio PRIMARY KEY (id_precio),
    CONSTRAINT fk_precio_tipo_comb FOREIGN KEY (id_tipo_combustible)
        REFERENCES Tipo_Combustible (id_tipo_combustible),
    CONSTRAINT ck_precio_tipo CHECK (tipo_precio IN ('SUBVENCIONADO','INTERNACIONAL')),
    CONSTRAINT ck_precio_valor CHECK (precio_litro > 0),
    CONSTRAINT ck_precio_fechas CHECK (vigente_hasta IS NULL OR vigente_hasta >= vigente_desde),
    CONSTRAINT uq_precio_vigencia UNIQUE (id_tipo_combustible, tipo_precio, vigente_desde)
);

COMMENT ON TABLE Precio_Combustible IS 'Precio por litro (m3 para GNV) subvencionado e internacional, con historial de vigencia';
COMMENT ON COLUMN Precio_Combustible.precio_litro IS 'Bolivianos por litro; en GNV, Bolivianos por m3';

