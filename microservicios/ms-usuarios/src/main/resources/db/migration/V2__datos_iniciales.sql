-- Usuarios de ejemplo (datos ficticios). Las claves están guardadas con BCrypt:
--   ana.perez@pasteleriadulce.cl -> Chefana2026
--   pedro.soto@panaderiasoto.cl  -> Panadero2026
--   demo@mastermartini.cl        -> Martini123
INSERT INTO usuarios (nombre, handle, correo, clave, telefono, rut, tipo_negocio, tamano_negocio, intereses, fecha_registro)
VALUES ('Ana Pérez', '@chefana', 'ana.perez@pasteleriadulce.cl',
        '$2a$10$oPxxfqZZI72DCgwm2YIsuudO/201nesm26Qklf37yXNNk0ZCcPJxq',
        '+56911112222', '12.345.678-5', 'Pastelería', 'Pequeña', 'Chocolatería,Pastelería,Decoración', '2026-10-01 09:00:00');

INSERT INTO usuarios (nombre, handle, correo, clave, telefono, rut, tipo_negocio, tamano_negocio, intereses, fecha_registro)
VALUES ('Pedro Soto', '@panaderosoto', 'pedro.soto@panaderiasoto.cl',
        '$2a$10$EfeehufgoIK32R5skAFfCuflGWtn9DAc6wCOoMUGw80TiV3Mpbhpy',
        '+56933334444', '15.678.901-2', 'Panadería', 'Mediana', 'Bollería,Masas,Salados', '2026-10-15 11:30:00');

INSERT INTO usuarios (nombre, handle, correo, clave, telefono, rut, tipo_negocio, tamano_negocio, intereses, fecha_registro)
VALUES ('Demo Martini', '@demomartini', 'demo@mastermartini.cl',
        '$2a$10$xpDyb9scQUlwvZXyyuNMHORP2WbDzuBluFrKSVoExeMjopxZSCxW6',
        '+56955556666', '11.111.111-1', 'Emprendedor', 'Micro', 'Gelato,Chocolatería,Pastelería', '2026-11-01 10:00:00');
