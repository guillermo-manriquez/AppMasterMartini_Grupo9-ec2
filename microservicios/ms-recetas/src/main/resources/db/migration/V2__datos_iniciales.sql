-- Recetas de ejemplo (datos ficticios). Ingredientes y pasos: uno por línea.
INSERT INTO recetas (titulo, descripcion, categoria, porciones, tiempo_minutos, dificultad, ingredientes, pasos, producto_martini, autor_nombre, autor_id, fecha_creacion, fecha_actualizacion)
VALUES ('Bombones de chocolate amargo con relleno de frambuesa',
        'Bombones brillantes de chocolate amargo templado con un ganache ácido de frambuesa. Ideales para vitrina de chocolatería.',
        'Chocolatería', 30, 120, 'Avanzada',
        '500 g de cobertura de chocolate amargo Ariba 72%
200 g de pulpa de frambuesa
150 g de crema de leche 35%
30 g de glucosa
40 g de mantequilla sin sal',
        'Templar la cobertura Ariba a 31 °C.
Encamisar los moldes de policarbonato y dejar cristalizar.
Calentar la pulpa, la crema y la glucosa, y verter sobre 200 g de chocolate.
Emulsionar, agregar la mantequilla y enfriar a 28 °C.
Rellenar los moldes, dejar reposar 12 horas y sellar con chocolate templado.
Desmoldar y guardar a 16 °C.',
        'Ariba', 'Ana Pérez', 1, '2026-11-10 10:00:00', '2026-11-10 10:00:00');

INSERT INTO recetas (titulo, descripcion, categoria, porciones, tiempo_minutos, dificultad, ingredientes, pasos, producto_martini, autor_nombre, autor_id, fecha_creacion, fecha_actualizacion)
VALUES ('Torta mousse de avellana',
        'Torta de tres texturas: bizcocho de cacao, crujiente de avellana y mousse aireada, terminada con glaseado espejo.',
        'Pastelería', 12, 180, 'Media',
        '1 bizcocho de cacao de 22 cm
250 g de pasta de avellana Caravella
300 g de crema de leche 35%
150 g de chocolate de leche
4 g de gelatina en hoja
100 g de feuilletine',
        'Hidratar la gelatina en agua fría.
Mezclar 100 g de pasta Caravella con el feuilletine y estirar sobre el bizcocho.
Fundir el chocolate con el resto de la pasta y agregar la gelatina.
Incorporar la crema semimontada en forma envolvente.
Montar la torta en aro, congelar 6 horas y glasear.',
        'Caravella', 'Ana Pérez', 1, '2026-11-15 09:30:00', '2026-11-15 09:30:00');

INSERT INTO recetas (titulo, descripcion, categoria, porciones, tiempo_minutos, dificultad, ingredientes, pasos, producto_martini, autor_nombre, autor_id, fecha_creacion, fecha_actualizacion)
VALUES ('Croissants decorados con glaseado de cacao',
        'Croissants de mantequilla clásicos con terminación de glaseado de cacao y decoración crocante.',
        'Bollería', 16, 240, 'Avanzada',
        '1 kg de harina de fuerza
120 g de azúcar
20 g de sal
40 g de levadura fresca
500 g de mantequilla para laminar
200 g de glaseado Decor Up cacao',
        'Preparar la masa base y refrigerar 12 horas.
Laminar con la mantequilla dando 3 vueltas simples.
Cortar triángulos, formar los croissants y fermentar 2 horas a 26 °C.
Hornear a 180 °C por 18 minutos.
Enfriar y decorar con el glaseado Decor Up.',
        'Decor Up', 'Pedro Soto', 2, '2026-11-20 08:00:00', '2026-11-20 08:00:00');

INSERT INTO recetas (titulo, descripcion, categoria, porciones, tiempo_minutos, dificultad, ingredientes, pasos, producto_martini, autor_nombre, autor_id, fecha_creacion, fecha_actualizacion)
VALUES ('Gelato de pistacho siciliano',
        'Gelato cremoso de pistacho con base blanca balanceada, listo para vitrina de heladería.',
        'Gelato', 20, 60, 'Media',
        '1 L de leche entera
250 g de crema de leche
220 g de azúcar
50 g de dextrosa
150 g de pasta de pistacho OraSì
5 g de estabilizante',
        'Mezclar los secos y agregarlos a la leche tibia.
Pasteurizar la base a 85 °C y enfriar a 4 °C.
Madurar la base 6 horas en frío.
Agregar la pasta OraSì y mantecar en la máquina.
Guardar en vitrina a -12 °C.',
        'OraSì', 'Demo Martini', 3, '2026-11-25 15:00:00', '2026-11-25 15:00:00');

INSERT INTO recetas (titulo, descripcion, categoria, porciones, tiempo_minutos, dificultad, ingredientes, pasos, producto_martini, autor_nombre, autor_id, fecha_creacion, fecha_actualizacion)
VALUES ('Quiche de verduras asadas',
        'Quiche salado con masa brisa crocante, verduras asadas y queso de cabra.',
        'Salados', 8, 75, 'Fácil',
        '1 masa brisa Maxime
3 huevos
200 ml de crema de leche
1 zapallo italiano
1 pimentón rojo
100 g de queso de cabra
Sal y pimienta',
        'Forrar un molde con la masa Maxime y hornear en blanco 10 minutos.
Asar las verduras en cubos a 200 °C.
Batir los huevos con la crema y condimentar.
Distribuir las verduras y el queso sobre la masa.
Verter la mezcla y hornear a 170 °C por 30 minutos.',
        'Maxime', 'Demo Martini', 3, '2026-11-28 12:00:00', '2026-11-28 12:00:00');
