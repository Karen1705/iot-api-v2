





DO $$ 
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'operacion') THEN
        CREATE TYPE Operacion AS ENUM (
            'ADELANTE', 'ATRAS', 'DETENER', 
            'VUELTA_ADELANTE_DERECHA', 'VUELTA_ADELANTE_IZQUIERDA',
            'VUELTA_ATRAS_DERECHA', 'VUELTA_ATRAS_IZQUIERDA',
            'GIRO_90_DERECHA', 'GIRO_90_IZQUIERDA',
            'GIRO_360_DERECHA', 'GIRO_360_IZQUIERDA'
        );
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'obstaculo') THEN
        CREATE TYPE Obstaculo AS ENUM (
            'OBS_ADELANTE', 'OBS_ADELANTE_IZQ', 'OBS_ADELANTE_DER', 
            'OBS_ADELANTE_IZQ_DER', 'OBS_RETROCEDE'
        );
    END IF;
END $$;





CREATE TABLE IF NOT EXISTS dispositivos (
    id_dispositivo SERIAL PRIMARY KEY,
    nombre_dispositivo VARCHAR(100) NOT NULL UNIQUE,
    fecha_creacion TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS ubicaciones (
    id_ubicacion SERIAL PRIMARY KEY,
    pais VARCHAR(100) NOT NULL,
    ciudad VARCHAR(100) NOT NULL,
    latitud NUMERIC(9,6) NOT NULL,
    longitud NUMERIC(10,6) NOT NULL,
    CONSTRAINT uq_ubicacion UNIQUE (pais, ciudad, latitud, longitud)
);


CREATE TABLE IF NOT EXISTS secuencias_demo (
    id_secuencia SERIAL PRIMARY KEY,
    nombre_secuencia VARCHAR(255) NOT NULL,
    fecha_creacion TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS pasos_secuencia_demo (
    id_paso BIGSERIAL PRIMARY KEY,
    id_secuencia INTEGER NOT NULL,
    numero_paso SMALLINT NOT NULL,
    codigo_operacion Operacion NOT NULL,
    CONSTRAINT fk_paso_secuencia FOREIGN KEY (id_secuencia) REFERENCES secuencias_demo(id_secuencia) ON DELETE CASCADE,
    CONSTRAINT uq_secuencia_paso UNIQUE (id_secuencia, numero_paso)
);


CREATE TABLE IF NOT EXISTS bitacora_eventos_iot (
    id_evento BIGSERIAL PRIMARY KEY,
    id_dispositivo INTEGER NOT NULL,
    id_ubicacion INTEGER,
    codigo_operacion Operacion,
    codigo_obstaculo Obstaculo,
    ip_cliente VARCHAR(45) NOT NULL,
    fecha_evento TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_evento_dispositivo FOREIGN KEY (id_dispositivo) REFERENCES dispositivos(id_dispositivo),
    CONSTRAINT fk_evento_ubicacion FOREIGN KEY (id_ubicacion) REFERENCES ubicaciones(id_ubicacion)
);




INSERT INTO dispositivos (id_dispositivo, nombre_dispositivo, fecha_creacion) 
VALUES 
(1, 'ROVER-CURIOSITY', CURRENT_TIMESTAMP), 
(2, 'DRON-INGENUITY', CURRENT_TIMESTAMP)
ON CONFLICT (nombre_dispositivo) DO NOTHING;


SELECT setval('dispositivos_id_dispositivo_seq', (SELECT MAX(id_dispositivo) FROM dispositivos));
