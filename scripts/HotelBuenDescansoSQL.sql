CREATE DATABASE IF NOT EXISTS HotelBuenDescanso CHARACTER SET utf8mb4;
USE HoterlBuenDescanso;

CREATE TABLE huespedes (
    rut_huesped VARCHAR(10) NOT NULL,
    nombre_huesped VARCHAR(80) NOT NULL,
    nacionalidad VARCHAR(40) NOT NULL,

    PRIMARY KEY (rut_huesped),
    CONSTRAINT chk_hotel_nacionalidad CHECK (nacionalidad IN (
        'Chilena', 'Argentina', 'Peruana', 'Boliviana', 'Colombiana',
        'Brasileña', 'Uruguaya', 'Paraguaya', 'Ecuatoriana', 'Venezolana'
    ))
);

CREATE TABLE reservas (
    codigo VARCHAR(5) NOT NULL,
    rut_huesped VARCHAR(10) NOT NULL,
    tipo_habitacion VARCHAR(15) NOT NULL,
    fecha_inicio DATE NOT NULL,
    noches INT NOT NULL,
    personas INT NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'Solicitada',
    wifi BOOLEAN NOT NULL DEFAULT FALSE,
    televisor BOOLEAN NOT NULL DEFAULT FALSE,
    banera BOOLEAN NOT NULL DEFAULT FALSE,
    sofa_cama BOOLEAN NOT NULL DEFAULT FALSE,
    minibar BOOLEAN NOT NULL DEFAULT FALSE,
    terraza_privada BOOLEAN NOT NULL DEFAULT FALSE,
    horas_gimnasio DOUBLE NOT NULL DEFAULT 0.0,

    PRIMARY KEY (codigo),
    FOREIGN KEY (rut_huesped) REFERENCES huespedes(rut_huesped),
    CONSTRAINT chk_hotel_tipo CHECK (tipo_habitacion IN ('Standard', 'Superior', 'Deluxe')),
    CONSTRAINT chk_hotel_noches CHECK (noches BETWEEN 1 AND 30),
    CONSTRAINT chk_hotel_personas CHECK (personas BETWEEN 1 AND 4),
    CONSTRAINT chk_hotel_estado CHECK (estado IN ('Solicitada', 'En curso', 'Finalizada')),
    CONSTRAINT chk_hotel_gimnasio CHECK (horas_gimnasio BETWEEN 0 AND 2)
);