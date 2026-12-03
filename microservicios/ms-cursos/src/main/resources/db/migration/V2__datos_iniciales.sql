-- Los 7 cursos y 38 lecciones que la app tenía en memoria (crearCursosIniciales en MainViewModel).
-- Se insertan con id explícito para que coincidan con los ids que ya usa la app.
-- precio en pesos chilenos (0 = gratis); colores en hexadecimal #RRGGBB; imagen = nombre del drawable en la app.

INSERT INTO cursos (id, modulo_numero, titulo, especialidades, nivel, chef, duracion, insumo_clave, resumen, descripcion_detallada, imagen, precio, precio_original, rating, reviews_count, siglas_badge, color_badge, color_fondo_card, descuento_badge)
VALUES (1, 1, 'Bombonería de Autor & Templado Preciso con Ariba', 'CHOCOLATERIA', 'Intermedio', 'Chef Matteo Rossi', '3h 20m', 'Ariba Cioccolato Puro',
        'Domina curvas de cristalización térmica, encamisados ultradelgados y ganaches estables de larga vida útil.',
        'Aprende de manera práctica junto al Maestro Chocolatero Matteo Rossi los secretos del templado profesional en mármol y por siembra utilizando coberturas de cacao fino Ariba Master Martini. Conocerás el manejo exacto de temperaturas (fusión, descenso y remonte) para asegurar brillo espejo, contracción limpia y una textura crocante irresistible.',
        'curso_bombones_finitos', 0, NULL, 5.0, 2431, 'Ar', '#5C3828', '#FBF4F0', 'Popular');

INSERT INTO lecciones (id, curso_id, numero, titulo, duracion_texto, contenido) VALUES
    (101, 1, 1, 'Introducción al Cacao y Variedades Ariba', '14 mins', 'Compara las coberturas Ariba según su sabor, fluidez y aplicación. Anota cuál elegirías para un relleno y cuál usarías para bañar una pieza.'),
    (102, 1, 2, 'Curva Térmica y Cristalización Beta Forma V', '22 mins', 'Identifica las tres etapas del templado: fusión, enfriamiento y remonte. Antes de practicar, consulta la curva indicada para la cobertura que elegiste y prepara un registro para anotar las temperaturas de cada etapa.'),
    (103, 1, 3, 'Encamisado de Moldes de Policarbonato', '18 mins', 'Prepara un molde limpio y seco. Durante la práctica, observa cómo se distribuye la cobertura por las cavidades y cómo cambia el grosor de la capa al retirar el exceso.'),
    (104, 1, 4, 'Ganache de Maracuyá y Ariba Blanco 31%', '25 mins', 'Organiza los ingredientes del relleno antes de empezar. Durante la práctica, observa cómo cambia la textura al incorporar el maracuyá a la cobertura blanca y registra el resultado.'),
    (105, 1, 5, 'Sellado de Fondo, Cristalización y Desmolde', '20 mins', 'Revisa el espacio que queda para cerrar cada bombón. Tras el desmolde, inspecciona la base y anota si hay grietas, bordes abiertos o piezas adheridas al molde.'),
    (106, 1, 6, 'Conservación, Empaque y Control de Humedad', '16 mins', 'Compara dos alternativas de empaque y explica cuál protege mejor los bombones del calor y la humedad durante el almacenamiento y traslado.');

INSERT INTO cursos (id, modulo_numero, titulo, especialidades, nivel, chef, duracion, insumo_clave, resumen, descripcion_detallada, imagen, precio, precio_original, rating, reviews_count, siglas_badge, color_badge, color_fondo_card, descuento_badge)
VALUES (2, 2, 'Entremets Modernos & Montado Estable con Decor Up', 'PASTELERIA_VITRINA', 'Básico', 'Chef Sofía Lombardi', '2h 45m', 'Decor Up UHT & Caravella',
        'Técnicas de batido al punto de nieve, estabilidad de vitrina a temperatura ambiente y mangas de precisión.',
        'Descubre las propiedades de alto rendimiento de la crema vegetal Decor Up de Master Martini. Este curso te enseñará la relación óptima de temperatura (4-6°C), tiempo de batido y técnicas para cuadruplicar el volumen sin riesgo de separación o cuarteado en tortas de vitrina.',
        'receta_ricette_hero', 0, NULL, 4.8, 1820, 'Du', '#00695C', '#F0FDF8', 'Recomendado');

INSERT INTO lecciones (id, curso_id, numero, titulo, duracion_texto, contenido) VALUES
    (201, 2, 1, 'Temperatura Óptima y Reposo de Decor Up', '12 mins', NULL),
    (202, 2, 2, 'Técnicas de Batido y Control de Volumen', '19 mins', NULL),
    (203, 2, 3, 'Mangueado de Bordes, Rosetas y Copetes', '24 mins', NULL),
    (204, 2, 4, 'Inclusión de Pulpa Ácida y Chocolate Caravella', '28 mins', NULL),
    (205, 2, 5, 'Comportamiento en Vitrina Refrigerada por 72h', '15 mins', NULL);

INSERT INTO cursos (id, modulo_numero, titulo, especialidades, nivel, chef, duracion, insumo_clave, resumen, descripcion_detallada, imagen, precio, precio_original, rating, reviews_count, siglas_badge, color_badge, color_fondo_card, descuento_badge)
VALUES (3, 3, 'Diplomado Bollería Laminada Europea con Margarina Maxime', 'BOLLERIA,MASAS_DE_HOJA,PRODUCTOS_DE_HORNEO', 'Avanzado', 'Chef Jean-Luc Ferrand', '4h 15m', 'Línea Maxime Laminación',
        'Control de plasticidad, pliegues franceses, fermentación controlada y alveolado de medialunas y croissants.',
        'Especialización avanzada en masas hojaldradas y bollería vienesa de alta gama. Profundizaremos en la plasticidad y punto de fusión constante de las margarinas técnicas Maxime de Grupo Unigrà, logrando capas crujientes y un alveolado panal de abeja digno de concurso internacional.',
        'curso_croissants_maxime', 7990, NULL, 4.9, 3120, 'Mx', '#E65100', '#FFF8E1', 'Bestseller');

INSERT INTO lecciones (id, curso_id, numero, titulo, duracion_texto, contenido) VALUES
    (301, 3, 1, 'Selección de Harinas de Fuerza W y Amasado', '25 mins', NULL),
    (302, 3, 2, 'Empaste y Temperatura de Margarina Maxime', '30 mins', NULL),
    (303, 3, 3, 'Pliegues Simples y Dobles: El Descanso Térmico', '35 mins', NULL),
    (304, 3, 4, 'Corte, Estirado y Laminado de Croissants', '28 mins', NULL),
    (305, 3, 5, 'Fermentación Lenta y Pincelado de Brillo', '22 mins', NULL),
    (306, 3, 6, 'Horneo a Convección y Análisis de Alveolos', '20 mins', NULL);

INSERT INTO cursos (id, modulo_numero, titulo, especialidades, nivel, chef, duracion, insumo_clave, resumen, descripcion_detallada, imagen, precio, precio_original, rating, reviews_count, siglas_badge, color_badge, color_fondo_card, descuento_badge)
VALUES (4, 4, 'Gelatería Italiana & Formulación Plant-Based OraSì', 'HELADERIA', 'Intermedio', 'Maestro Paolo Conti', '2h 30m', 'OraSì Barista Avena & Soja',
        'Balanceo de azúcares, sólidos no grasos (PAC/POD) y texturas sedosas 100% libres de lactosa.',
        'Aprende a formular y producir auténtico gelato italiano artesanal sin lácteos utilizando las bebidas vegetales de barista OraSì. Aprenderás el cálculo de balanceo entre poder anticongelante y dulzor relativo, manteniendo elasticidad y cremosidad a -14°C.',
        'receta_gelato', 0, NULL, 4.9, 950, 'Or', '#2E7D32', '#F1F8E9', 'Gratis');

INSERT INTO lecciones (id, curso_id, numero, titulo, duracion_texto, contenido) VALUES
    (401, 4, 1, 'Conceptos de PAC, POD y Grasas Vegetales', '20 mins', NULL),
    (402, 4, 2, 'Emulsión en Caliente con OraSì Barista', '25 mins', NULL),
    (403, 4, 3, 'Mantencación y Manteñado a -14°C', '22 mins', NULL),
    (404, 4, 4, 'Servicio y Espatulado en Vitrina', '18 mins', NULL);

INSERT INTO cursos (id, modulo_numero, titulo, especialidades, nivel, chef, duracion, insumo_clave, resumen, descripcion_detallada, imagen, precio, precio_original, rating, reviews_count, siglas_badge, color_badge, color_fondo_card, descuento_badge)
VALUES (5, 5, 'Masterclass Chocolatería 3D & Escultura Ariba 72%', 'CHOCOLATERIA', 'Avanzado Pro', 'Chef Matteo Rossi', '5h 30m', 'Ariba Fondente 72% & Manteca',
        'Arquitectura estructural en chocolate, uso de nitrógeno líquido, aerógrafo y modelado de piezas gigantes.',
        'La masterclass insignia de Master Martini Academy para profesionales de alta repostería. Desarrolla habilidades escultóricas con chocolate oscuro puro Ariba Fondente 72%, aplicando técnicas de encastre mecánico, pegado criogénico y terminaciones aterciopeladas con pistola y manteca de cacao pura.',
        'curso_chocolateria_nueva', 9990, NULL, 5.0, 4890, 'Ar', '#4A148C', '#F3E5F5', '30% OFF');

INSERT INTO lecciones (id, curso_id, numero, titulo, duracion_texto, contenido) VALUES
    (501, 5, 1, 'Propiedades Mecánicas del Cacao al 72%', '28 mins', NULL),
    (502, 5, 2, 'Moldeado de Vigas y Cilindros de Apoyo', '32 mins', NULL),
    (503, 5, 3, 'Pegado Estructural y Choque Criogénico', '35 mins', NULL),
    (504, 5, 4, 'Modelado Orgánico de Pétalos y Hojas Curvas', '40 mins', NULL),
    (505, 5, 5, 'Acabado Terciopelo con Aerógrafo y Manteca', '30 mins', NULL),
    (506, 5, 6, 'Equilibrio, Centro de Gravedad y Montaje', '45 mins', NULL),
    (507, 5, 7, 'Embalaje Antichoque y Transporte a Eventos', '25 mins', NULL);

INSERT INTO cursos (id, modulo_numero, titulo, especialidades, nivel, chef, duracion, insumo_clave, resumen, descripcion_detallada, imagen, precio, precio_original, rating, reviews_count, siglas_badge, color_badge, color_fondo_card, descuento_badge)
VALUES (6, 6, 'Alta Pastelería & Glaseados Espejo con Mirall', 'PASTELERIA_VITRINA', 'Intermedio - Pro', 'Chef Sofía Lombardi', '3h 40m', 'Glaseados Mirall Frutti & Cioccolato',
        'Coberturas espejo de reflejo perfecto, curvas de vertido a 32°C y combinación con bizcochos dacquoise.',
        'Lleva tus vitrinas al siguiente nivel con la línea de glaseados profesionales Mirall Master Martini. Domina el vertido uniforme sin burbujas sobre mousses ultracongeladas a -18°C y el efecto telaraña marmoleado.',
        'curso_glaseado_mirall', 8990, NULL, 4.9, 1430, 'Mi', '#AD1457', '#FCE4EC', 'Nuevo');

INSERT INTO lecciones (id, curso_id, numero, titulo, duracion_texto, contenido) VALUES
    (601, 6, 1, 'Congelación y Desmolde de Entremets Silikomart', '20 mins', NULL),
    (602, 6, 2, 'Termodinámica y Fluidez del Glaseado Mirall', '26 mins', NULL),
    (603, 6, 3, 'Técnica de Baño de Cascada Bicolor', '32 mins', NULL),
    (604, 6, 4, 'Decoración con Crispy Balls y Pan de Oro', '22 mins', NULL),
    (605, 6, 5, 'Corte Preciso y Porcionado en Mini Gateaux', '18 mins', NULL);

INSERT INTO cursos (id, modulo_numero, titulo, especialidades, nivel, chef, duracion, insumo_clave, resumen, descripcion_detallada, imagen, precio, precio_original, rating, reviews_count, siglas_badge, color_badge, color_fondo_card, descuento_badge)
VALUES (7, 7, 'Cremas Finas de Relleno & Mousses Bravo Crem', 'PASTELERIA_VITRINA', 'Básico - Intermedio', 'Maestro Paolo Conti', '2h 55m', 'Bravo Crem & Pastas Concentradas',
        'Mousses ligeras, rellenos de larga duración sin decantación y estabilidad en postres de vaso.',
        'Aprende a formular rellenos suaves y untuosos con Bravo Crem. Su fórmula de alta tolerancia al calor y acidez la convierte en el aliado ideal para repostería masiva y cafeterías de alto flujo.',
        'receta_pasteleria', 6990, NULL, 4.8, 890, 'Br', '#1565C0', '#E3F2FD', 'Membresía Pro');

INSERT INTO lecciones (id, curso_id, numero, titulo, duracion_texto, contenido) VALUES
    (701, 7, 1, 'Características de Emulsión de Bravo Crem', '16 mins', NULL),
    (702, 7, 2, 'Integración con Chocolate Tibio y Gelificantes', '24 mins', NULL),
    (703, 7, 3, 'Mousse Ligera de Café y Avellana Europea', '28 mins', NULL),
    (704, 7, 4, 'Montaje de Postres en Vaso y Vasitos Finger Food', '22 mins', NULL),
    (705, 7, 5, 'Envasado Hermético y Vida Útil en Frío', '15 mins', NULL);

