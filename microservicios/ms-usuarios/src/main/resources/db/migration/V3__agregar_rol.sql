-- M07: rol de cada usuario (CLIENTE, CHEF o ADMIN). Todos los existentes quedan como CLIENTE.
ALTER TABLE usuarios ADD COLUMN rol VARCHAR(20) NOT NULL DEFAULT 'CLIENTE';

-- Un usuario semilla por rol:
--   demo@mastermartini.cl        -> CLIENTE (Martini123): sigue siendo la cuenta normal de prueba
--   pedro.soto@panaderiasoto.cl  -> CLIENTE (Panadero2026)
--   ana.perez@pasteleriadulce.cl -> CHEF    (Chefana2026)
--   admin@mastermartini.cl       -> ADMIN   (Admin2026, clave guardada con BCrypt)
UPDATE usuarios SET rol = 'CLIENTE' WHERE correo = 'demo@mastermartini.cl';
UPDATE usuarios SET rol = 'CHEF' WHERE correo = 'ana.perez@pasteleriadulce.cl';

INSERT INTO usuarios (nombre, handle, correo, clave, telefono, rut, tipo_negocio, tamano_negocio, intereses, fecha_registro, rol)
VALUES ('Admin Martini', '@adminmartini', 'admin@mastermartini.cl',
        '$2a$10$2W91cm7RD40iQgl75tEbz.S9CAbXwN1cbl/6SmF7xINNmHEqb8YTC',
        '+56977770000', '22.222.222-2', 'Emprendedor', 'Micro', 'Gelato,Pastelería', '2026-12-02 09:00:00', 'ADMIN');
