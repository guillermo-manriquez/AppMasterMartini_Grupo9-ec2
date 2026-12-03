-- M13: módulos, contenido real de las 38 lecciones, video opcional por lección y quiz final por curso.
-- Un curso queda terminado cuando se completan todas las lecciones Y se aprueba el quiz (>= 60%).

CREATE TABLE modulos (
    curso_id BIGINT       NOT NULL,
    numero   INT          NOT NULL,
    titulo   VARCHAR(150) NOT NULL,
    PRIMARY KEY (curso_id, numero),
    CONSTRAINT fk_modulos_curso FOREIGN KEY (curso_id) REFERENCES cursos (id) ON DELETE CASCADE
);

-- Número de módulo al que pertenece la lección, y nombre del video (recurso raw de la app) si tiene
ALTER TABLE lecciones ADD COLUMN modulo INT NOT NULL DEFAULT 1;
ALTER TABLE lecciones ADD COLUMN video VARCHAR(100);

-- Preguntas de opción múltiple; opciones una por línea, respuesta_correcta = índice (0..n-1). Nunca se envía a la app.
CREATE TABLE preguntas (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    curso_id           BIGINT       NOT NULL,
    numero             INT          NOT NULL,
    enunciado          VARCHAR(300) NOT NULL,
    opciones           TEXT         NOT NULL,
    respuesta_correcta INT          NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_preguntas_curso FOREIGN KEY (curso_id) REFERENCES cursos (id) ON DELETE CASCADE,
    CONSTRAINT uk_preguntas_curso_numero UNIQUE (curso_id, numero)
);

ALTER TABLE inscripciones ADD COLUMN quiz_aprobado BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE inscripciones ADD COLUMN quiz_porcentaje INT;
-- Las inscripciones que ya habían terminado (regla anterior) se respetan
UPDATE inscripciones SET quiz_aprobado = TRUE WHERE fecha_termino IS NOT NULL;

-- ===================== Curso 1 =====================
INSERT INTO modulos (curso_id, numero, titulo) VALUES
    (1, 1, 'Fundamentos del chocolate'),
    (1, 2, 'Elaboración del bombón'),
    (1, 3, 'Terminación y venta');
UPDATE lecciones SET modulo = 1, contenido = '# Objetivo
Reconocer los tipos de cobertura Ariba y elegir la adecuada para cada uso: bañar, moldear o rellenar.

# Qué es una cobertura
Una cobertura es un chocolate con más manteca de cacao que un chocolate de mesa. Esa manteca extra le da fluidez al fundirse y permite capas finas y brillantes. El porcentaje indica el total de sólidos de cacao (pasta + manteca): un 72% es más amargo y estructurado; una cobertura de leche o blanca es más dulce y se funde a menor temperatura.

# Insumos y materiales
- Cobertura Ariba amarga, de leche y blanca
- Cucharas limpias y papel mantequilla
- Libreta de cata

# Paso a paso
1. Prueba un disco de cada cobertura a temperatura ambiente.
2. Anota sabor, dulzor, amargor y cómo se funde en la boca.
3. Funde 50 g de cada una y observa su fluidez al dejarla caer desde una cuchara.
4. Decide cuál usarías para encamisar moldes (más fluida) y cuál para un relleno de ganache (más sabor).

# Errores comunes
- Elegir la cobertura solo por el porcentaje, sin probar su fluidez.
- Usar chocolate de mesa o sucedáneos para bombones: no cristalizan con brillo ni contracción.' WHERE id = 101;
UPDATE lecciones SET modulo = 1, contenido = '# Objetivo
Entender por qué se templa el chocolate y dominar la curva de temperaturas.

# Por qué templar
La manteca de cacao puede cristalizar de seis formas distintas; solo la forma V da brillo, quiebre limpio (snap) y contracción para desmoldar. Templar es fundir todos los cristales y luego formar únicamente cristales estables.

# Curva orientativa
- Amargo: fundir a 45–50 °C, bajar a 27–28 °C, subir a 31–32 °C
- Leche: 40–45 °C, bajar a 26–27 °C, subir a 29–30 °C
- Blanco: 40 °C, bajar a 25–26 °C, subir a 28–29 °C
Confirma siempre la curva en la ficha técnica de la cobertura Ariba que uses.

# Paso a paso (método por siembra)
1. Funde dos tercios de la cobertura a la temperatura de fusión.
2. Agrega el tercio restante en discos y mezcla hasta bajar a la temperatura de trabajo.
3. Retira los discos que no se hayan fundido.
4. Haz la prueba: unta la punta de un cuchillo y espera 5 minutos a 18–20 °C. Debe endurecer parejo y brillante.

# Errores comunes
- Medir la temperatura en un solo punto del bol: revuelve antes de leer.
- Dejar que entre agua o vapor: el chocolate se espesa y se arruina.' WHERE id = 102;
UPDATE lecciones SET modulo = 2, contenido = '# Objetivo
Encamisar moldes de policarbonato con una capa delgada y pareja que se desmolde sola.

# Insumos y materiales
- Moldes de policarbonato limpios y secos
- Cobertura Ariba templada
- Algodón, espátula y rejilla

# Paso a paso
1. Pule el interior del molde con algodón: el brillo del bombón copia el del molde.
2. Llena las cavidades con chocolate templado.
3. Golpea suavemente el molde contra la mesa para sacar burbujas.
4. Voltea el molde sobre el bol y deja escurrir el exceso.
5. Raspa la superficie con la espátula y deja el molde boca abajo sobre la rejilla.
6. Deja cristalizar 10–15 minutos a 16–18 °C antes de rellenar.

# Cómo saber si quedó bien
La capa debe ser fina (1–2 mm) y del mismo grosor en paredes y fondo. Si se ve más gruesa en el fondo, escurriste poco tiempo.

# Errores comunes
- Moldes fríos o húmedos: aparecen manchas blancas.
- Capa demasiado gruesa: el bombón queda duro y con poco relleno.' WHERE id = 103;
UPDATE lecciones SET modulo = 2, contenido = '# Objetivo
Preparar una ganache estable de maracuyá con cobertura blanca, apta para rellenar bombones.

# Insumos (para un molde de 24 cavidades)
- 200 g de cobertura blanca Ariba
- 70 g de pulpa de maracuyá
- 30 g de crema de leche
- 10 g de glucosa
- 15 g de mantequilla a temperatura ambiente

# Paso a paso
1. Calienta la pulpa, la crema y la glucosa hasta 60 °C.
2. Vierte sobre la cobertura en tres partes, emulsionando desde el centro con espátula.
3. Termina con mixer de inmersión, sin incorporar aire.
4. Cuando baje a 35 °C, agrega la mantequilla.
5. Rellena los moldes encamisados a 28–29 °C, dejando 2 mm libres para el sellado.

# Por qué funciona
La glucosa retiene agua y alarga la vida útil; emulsionar bien evita que la grasa se separe. Una ganache blanca es más blanda, por eso lleva menos líquido que una de chocolate amargo.

# Errores comunes
- Rellenar con la ganache muy caliente: derrite la capa de chocolate.
- Agregar la pulpa fría: la ganache se corta y se ve granulosa.' WHERE id = 104;
UPDATE lecciones SET modulo = 2, contenido = '# Objetivo
Sellar, cristalizar y desmoldar los bombones sin grietas ni bordes abiertos.

# Paso a paso
1. Deja que la ganache forme costra: 12 a 24 horas a 16–18 °C.
2. Calienta apenas la superficie del molde con una pistola de calor para que el sello se pegue a las paredes.
3. Cubre con chocolate templado y raspa con la espátula en un solo movimiento.
4. Deja cristalizar 20 minutos a 16–18 °C y luego 10 minutos en frío.
5. Voltea el molde sobre una superficie limpia y golpea suave: los bombones deben caer solos.

# Cómo revisar el resultado
- Base plana y cerrada, sin relleno a la vista
- Brillo parejo en la cara del molde
- Ningún bombón pegado: si se pegan, el templado falló o faltó cristalización

# Errores comunes
- Sellar sin que la ganache tenga costra: el relleno se mezcla con el sello.
- Meter el molde al congelador: la condensación deja manchas y el chocolate pierde brillo.' WHERE id = 105;
UPDATE lecciones SET modulo = 3, contenido = '# Objetivo
Conservar y empacar los bombones para que lleguen al cliente como salieron del molde.

# Condiciones de conservación
- Temperatura: 15–18 °C, estable
- Humedad relativa: bajo 60%
- Lejos de la luz y de olores fuertes (el chocolate los absorbe)

# Alternativas de empaque
- Cajas de cartón con bandeja interna: protegen del golpe y la luz.
- Bolsas metalizadas con cierre: mejor barrera contra humedad y olores.
- Cápsulas de papel individuales: evitan el roce y las marcas.

# Paso a paso
1. Manipula los bombones con guantes o pinzas.
2. Colócalos en cápsulas y luego en la bandeja.
3. Cierra la caja y rotula con fecha de elaboración y vida útil.
4. Para traslados en verano, usa caja térmica sin hielo en contacto directo.

# Errores comunes
- Guardar en el refrigerador sin protección: al sacarlos se condensa agua y aparece el blanqueamiento por azúcar.
- Empacar bombones recién sellados: necesitan cristalizar completos.' WHERE id = 106;
UPDATE lecciones SET video = 'video_don_saco_roto_1' WHERE id = 103;
INSERT INTO preguntas (curso_id, numero, enunciado, opciones, respuesta_correcta) VALUES
    (1, 1, '¿Qué forma cristalina de la manteca de cacao buscamos al templar?', 'Forma IV
Forma V
Forma VI
Forma III', 1),
    (1, 2, '¿Cuál es una temperatura de trabajo habitual para una cobertura amarga templada?', '31–32 °C
38–40 °C
45–50 °C
24–25 °C', 0),
    (1, 3, '¿Para qué se golpea el molde después de llenarlo con chocolate?', 'Para darle brillo
Para templar el chocolate
Para enfriarlo más rápido
Para sacar burbujas de aire', 3),
    (1, 4, '¿Por qué se agrega glucosa a la ganache?', 'Para darle color
Para hacerla más amarga
Para que retenga agua y dure más
Para endurecerla', 2),
    (1, 5, '¿Cuál es la mejor forma de conservar los bombones terminados?', 'En el refrigerador sin envase
A 15–18 °C y baja humedad
Al sol para que no se humedezcan
En el congelador', 1);

-- ===================== Curso 2 =====================
INSERT INTO modulos (curso_id, numero, titulo) VALUES
    (2, 1, 'La crema Decor Up'),
    (2, 2, 'Decoración y rellenos'),
    (2, 3, 'Vitrina');
UPDATE lecciones SET modulo = 1, contenido = '# Objetivo
Preparar la crema vegetal Decor Up en las condiciones correctas antes de batir.

# Por qué importa la temperatura
Las cremas vegetales para batir atrapan aire gracias a su grasa cristalizada. Si la crema está tibia, la grasa no sostiene las burbujas y el volumen cae. Por eso Decor Up debe batirse fría, entre 4 y 6 °C.

# Insumos y materiales
- Decor Up refrigerada al menos 12 horas
- Bol y globo de la batidora limpios y fríos
- Termómetro

# Paso a paso
1. Refrigera la crema de un día para otro, nunca la congeles.
2. Agita el envase antes de abrirlo para homogeneizar.
3. Mide la temperatura: debe estar entre 4 y 6 °C.
4. Enfría el bol 10 minutos en refrigeración si la cocina está calurosa.
5. Usa la crema apenas la sacas del frío.

# Errores comunes
- Batir crema recién comprada que viajó sin frío.
- Congelar la crema: se separa y no vuelve a montar.' WHERE id = 201;
UPDATE lecciones SET modulo = 1, contenido = '# Objetivo
Batir Decor Up hasta el punto justo y lograr el máximo volumen sin sobrebatir.

# Puntos de batido
- Punto letra: marca surcos que se borran; para mousses y rellenos.
- Punto firme: forma picos que se mantienen; para decorar con manga.
- Sobrebatido: aspecto granuloso y opaco; ya no se puede usar para decorar.

# Paso a paso
1. Vierte la crema fría en el bol (máximo un tercio de su capacidad).
2. Bate a velocidad media durante el primer minuto.
3. Sube a velocidad alta y observa la textura cada 30 segundos.
4. Detente al llegar al punto que necesitas.
5. Si vas a saborizar, agrega el saborizante al inicio, no al final.

# Rendimiento
Una crema vegetal bien batida puede multiplicar varias veces su volumen; anota en tu registro cuánto rindió 1 L para calcular costos.

# Errores comunes
- Llenar el bol hasta arriba: no entra aire y rinde menos.
- Seguir batiendo "por seguridad": la crema se pasa en segundos.' WHERE id = 202;
UPDATE lecciones SET modulo = 2, contenido = '# Objetivo
Decorar bordes, rosetas y copetes parejos con manga pastelera.

# Insumos y materiales
- Decor Up batida a punto firme
- Mangas desechables
- Boquillas rizada abierta y lisa
- Torta base ya cubierta

# Paso a paso
1. Llena la manga solo hasta la mitad y gira el extremo para cerrarla.
2. Sostén la manga con la mano dominante y guía con la otra.
3. Para una roseta: manga vertical, presiona, gira en círculo y corta el flujo antes de levantar.
4. Para el borde: manga a 45°, presión constante y avance regular.
5. Practica primero sobre papel mantequilla y luego pasa a la torta.

# Consejo de vitrina
Haz todas las rosetas con la misma cantidad de presión contando mentalmente; así quedan del mismo tamaño y las porciones se ven iguales.

# Errores comunes
- Llenar demasiado la manga: el calor de la mano entibia la crema.
- Levantar la manga sin cortar el flujo: quedan colas.' WHERE id = 203;
UPDATE lecciones SET modulo = 2, contenido = '# Objetivo
Incorporar pulpa de fruta ácida y chocolate a la crema sin que pierda estabilidad.

# Insumos
- 500 g de Decor Up batida a punto letra
- 120 g de pulpa de frambuesa o maracuyá
- 100 g de crema de avellana y cacao Caravella

# Paso a paso: crema de fruta
1. Reduce la pulpa a fuego suave hasta perder un tercio de su agua.
2. Enfría la pulpa por completo.
3. Incorpórala en forma envolvente, en dos partes.

# Paso a paso: crema de avellana
1. Entibia la crema Caravella a 30 °C para que esté fluida.
2. Mezcla una porción de crema batida con la Caravella para igualar texturas.
3. Incorpora esa mezcla al resto con movimientos envolventes.

# Por qué funciona
El exceso de agua y de acidez debilita la espuma; por eso se reduce la pulpa. Igualar texturas evita grumos y que la crema se baje.

# Errores comunes
- Agregar pulpa fría directo del refrigerador a una crema muy firme: se forman grumos.
- Batir con la batidora después de agregar la fruta: se pierde el aire.' WHERE id = 204;
UPDATE lecciones SET modulo = 3, contenido = '# Objetivo
Asegurar que una torta decorada con Decor Up se mantenga presentable durante 72 horas en vitrina.

# Condiciones de vitrina
- Temperatura de 2 a 4 °C
- Torta protegida del aire directo del ventilador
- Rotación: primero lo que entró primero

# Prueba de estabilidad
1. Decora tres porciones iguales.
2. Fotografíalas al montar, a las 24, 48 y 72 horas.
3. Anota si aparecen grietas, si la crema se humedece o si las rosetas se caen.
4. Compara con una crema láctea en las mismas condiciones.

# Qué observar
Una crema vegetal bien batida mantiene la forma de las rosetas y no suelta líquido. Si suelta agua, revisa la temperatura de batido o el exceso de fruta.

# Errores comunes
- Sacar la torta para mostrarla y volverla a guardar varias veces: el cambio de temperatura condensa agua.
- Rotular sin fecha: imposible controlar las 72 horas.' WHERE id = 205;
UPDATE lecciones SET video = 'video_don_saco_roto_1' WHERE id = 203;
INSERT INTO preguntas (curso_id, numero, enunciado, opciones, respuesta_correcta) VALUES
    (2, 1, '¿A qué temperatura debe estar Decor Up antes de batir?', 'A temperatura ambiente
Congelada
Entre 4 y 6 °C
Entre 15 y 18 °C', 2),
    (2, 2, '¿Qué punto de batido se usa para decorar con manga?', 'Punto letra
Punto firme
Sobrebatido
Líquido', 1),
    (2, 3, '¿Por qué se reduce la pulpa de fruta antes de agregarla?', 'Para quitarle agua y que no debilite la crema
Para que sea más dulce
No se debe reducir
Para cambiar su color', 0),
    (2, 4, '¿Hasta qué parte se recomienda llenar la manga?', 'Solo la boquilla
Da lo mismo
Hasta arriba
Hasta la mitad', 3),
    (2, 5, '¿Qué causa que aparezca agua en una torta en vitrina?', 'Usar boquilla rizada
Mantenerla a 2–4 °C
Sacarla y guardarla varias veces
Rotularla con fecha', 2);

-- ===================== Curso 3 =====================
INSERT INTO modulos (curso_id, numero, titulo) VALUES
    (3, 1, 'Masa y materia grasa'),
    (3, 2, 'Laminado y formado'),
    (3, 3, 'Fermentación y horneo');
UPDATE lecciones SET modulo = 1, contenido = '# Objetivo
Elegir la harina adecuada y preparar una masa base (détrempe) para croissants.

# La harina
Para laminar se necesita harina de fuerza: su gluten resiste el estirado sin romperse y retiene el gas de la fermentación. La fuerza se expresa con el valor W; para croissants se usan harinas de W medio-alto.

# Insumos (receta base)
- 1 kg de harina de fuerza
- 120 g de azúcar
- 20 g de sal
- 40 g de levadura fresca
- 550 ml de agua o leche fría
- 50 g de margarina Maxime de masa

# Paso a paso
1. Mezcla los secos, separando la sal de la levadura.
2. Agrega el líquido frío y amasa en velocidad baja hasta integrar.
3. Agrega la materia grasa y amasa solo hasta una masa lisa; no busques un gluten muy desarrollado.
4. Aplana la masa en un rectángulo, envuélvela y refrigera 12 horas.

# Errores comunes
- Amasar de más: la masa se retrae al laminar.
- Usar líquido tibio: la levadura se activa antes de tiempo.' WHERE id = 301;
UPDATE lecciones SET modulo = 1, contenido = '# Objetivo
Preparar el empaste con margarina Maxime de laminación a la temperatura y plasticidad correctas.

# Plasticidad
La materia grasa de laminación debe doblarse sin quebrarse y sin derretirse. Si está muy fría se rompe en trozos; si está muy blanda se mezcla con la masa y se pierden las capas. La idea es que masa y grasa tengan la misma consistencia.

# Paso a paso
1. Saca la margarina Maxime del frío y golpéala con el uslero entre dos papeles.
2. Forma un cuadrado parejo de 1 cm de grosor.
3. Compara su firmeza con la de la masa: deben sentirse parecidas al presionar.
4. Estira la masa en un rectángulo del doble de tamaño que la grasa.
5. Coloca la grasa al centro, cierra la masa sobre ella y sella los bordes.

# Errores comunes
- Grasa más dura que la masa: se quiebra y quedan zonas sin capas.
- Dejar aire atrapado al cerrar: se forman burbujas al laminar.
- Trabajar en una cocina muy calurosa sin pausas en frío.' WHERE id = 302;
UPDATE lecciones SET modulo = 2, contenido = '# Objetivo
Dar los pliegues que crean las capas y respetar el descanso en frío entre cada uno.

# Pliegue simple y doble
- Pliegue simple (en tres): la masa se dobla como una carta; multiplica las capas por 3.
- Pliegue doble (en cuatro): ambos extremos al centro y se cierra como un libro; multiplica por 4.
Un esquema clásico para croissant es dar tres pliegues simples.

# Paso a paso
1. Estira el empaste en una tira larga de 6–7 mm de grosor.
2. Da el primer pliegue simple y gira la masa 90°.
3. Envuelve y refrigera 30 minutos.
4. Repite estirado, pliegue y descanso hasta completar los pliegues.
5. Marca con los dedos cuántos pliegues lleva cada masa.

# Por qué descansar
El frío vuelve a endurecer la grasa y el reposo relaja el gluten. Sin descanso, la masa se retrae y la grasa se rompe.

# Errores comunes
- Estirar siempre en la misma dirección: las capas quedan desparejas.
- Usar demasiada harina para espolvorear: reseca las capas.' WHERE id = 303;
UPDATE lecciones SET modulo = 2, contenido = '# Objetivo
Cortar y formar croissants del mismo tamaño y con forma regular.

# Insumos y materiales
- Masa laminada fría
- Regla, cuchillo o rueda cortadora
- Bandeja con papel

# Paso a paso
1. Estira la masa a 4 mm de grosor y 25 cm de ancho.
2. Marca la base de los triángulos cada 9–10 cm.
3. Corta triángulos con cortes limpios, sin arrastrar el cuchillo.
4. Haz un pequeño corte en la base y estira suavemente la punta.
5. Enrolla desde la base hacia la punta sin apretar.
6. Deja la punta debajo del croissant en la bandeja.

# Control de calidad
Pesa cinco croissants: no deberían variar más de unos pocos gramos entre sí. Las capas deben verse en los costados del corte.

# Errores comunes
- Cuchillo sin filo: aplasta las capas y el croissant no abre.
- Enrollar apretado: el centro queda crudo y denso.' WHERE id = 304;
UPDATE lecciones SET modulo = 3, contenido = '# Objetivo
Fermentar los croissants hasta el punto justo y pincelarlos para un brillo dorado.

# Condiciones de fermentación
- Temperatura de 26 a 28 °C, sin pasar de 28 °C para que la grasa no se derrita
- Humedad de 75 a 80% para que la superficie no forme costra
- Tiempo orientativo: 2 a 2,5 horas

# Cómo saber si está listo
El croissant aumenta claramente su volumen, se ve aireado, las capas se separan levemente y tiembla al mover la bandeja.

# Pincelado
1. Bate huevo entero con una pizca de sal.
2. Pincela con brocha suave solo la superficie, sin tocar los cortes.
3. Si fermentas en frío durante la noche, pincela al sacarlos.

# Errores comunes
- Cámara muy caliente: la grasa se escurre y el croissant pierde las capas.
- Pincelar sobre los cortes: el huevo pega las capas y no abren en el horno.' WHERE id = 305;
UPDATE lecciones SET modulo = 3, contenido = '# Objetivo
Hornear los croissants y evaluar el alveolado del interior.

# Horneo
- Horno convector precalentado a 170–180 °C
- Tiempo orientativo: 15 a 18 minutos según tamaño
- Color dorado intenso y parejo; la base también debe estar dorada

# Paso a paso
1. Coloca las bandejas dejando espacio para que circule el aire.
2. No abras el horno durante los primeros 10 minutos.
3. Gira las bandejas a mitad de horneo si tu horno dora disparejo.
4. Enfría sobre rejilla.
5. Corta un croissant por la mitad a lo largo.

# Análisis del corte
Un buen interior muestra alveolos abiertos tipo panal de abeja, separados por paredes finas. Un centro compacto indica poca fermentación o masa trabajada en caliente; huecos grandes y vacíos indican exceso de fermentación.

# Errores comunes
- Sacar los croissants pálidos: se ablandan al enfriar.
- Hornear con la cámara llena de vapor: la superficie no se pone crujiente.' WHERE id = 306;
UPDATE lecciones SET video = 'video_don_saco_roto_1' WHERE id = 304;
INSERT INTO preguntas (curso_id, numero, enunciado, opciones, respuesta_correcta) VALUES
    (3, 1, '¿Qué tipo de harina se recomienda para masas laminadas?', 'Harina integral fina
Maicena
Harina sin polvos de baja fuerza
Harina de fuerza', 3),
    (3, 2, '¿Cómo deben sentirse la masa y la margarina al empastar?', 'La grasa mucho más dura
La grasa derretida
Con una firmeza parecida
La masa congelada', 2),
    (3, 3, '¿Por cuánto multiplica las capas un pliegue simple?', 'Por 2
Por 3
Por 4
Por 6', 1),
    (3, 4, '¿Cuál es la temperatura máxima recomendada para fermentar croissants?', '28 °C
35 °C
40 °C
20 °C', 0),
    (3, 5, '¿Qué indica un interior compacto y sin alveolos?', 'Exceso de huevo
Horno muy frío
Fermentación correcta
Poca fermentación o masa trabajada en caliente', 3);

-- ===================== Curso 4 =====================
INSERT INTO modulos (curso_id, numero, titulo) VALUES
    (4, 1, 'Formulación'),
    (4, 2, 'Producción y servicio');
UPDATE lecciones SET modulo = 1, contenido = '# Objetivo
Entender los conceptos que equilibran una receta de gelato: POD, PAC y sólidos.

# Conceptos clave
- POD (poder edulcorante): cuánto endulza un azúcar comparado con la sacarosa (sacarosa = 100).
- PAC (poder anticongelante): cuánto baja el punto de congelación. Un PAC alto da un gelato más blando a la misma temperatura.
- Sólidos totales: todo lo que no es agua. Con pocos sólidos el gelato queda con hielo; con demasiados, pesado y arenoso.

# Ejemplo
La dextrosa endulza menos que la sacarosa pero tiene un PAC mayor. Reemplazar parte de la sacarosa por dextrosa ablanda el gelato sin hacerlo más dulce.

# Grasas vegetales
En una base sin lácteos, la grasa viene de la bebida vegetal OraSì y de ingredientes como pastas de frutos secos. La grasa aporta cremosidad y estructura.

# Actividad
1. Anota los azúcares que usarías en una base de 1 kg.
2. Calcula su POD y PAC con la tabla del curso.
3. Ajusta hasta lograr un gelato servible a -12/-14 °C.

# Errores comunes
- Subir el azúcar para ablandar: el gelato queda empalagoso.' WHERE id = 401;
UPDATE lecciones SET modulo = 1, contenido = '# Objetivo
Preparar una base de gelato vegetal emulsionada en caliente con OraSì Barista.

# Insumos (1 kg de base)
- 650 g de bebida OraSì Barista avena o soja
- 160 g de sacarosa
- 40 g de dextrosa
- 80 g de pasta de avellana o pistacho
- 5 g de estabilizante para gelato
- Resto: agua o más bebida hasta completar 1 kg

# Paso a paso
1. Mezcla el estabilizante con el azúcar antes de agregarlo, para que no forme grumos.
2. Calienta la bebida a 40 °C y agrega los secos en lluvia, mezclando.
3. Agrega la pasta de frutos secos.
4. Pasteuriza a 85 °C y emulsiona con mixer.
5. Enfría rápido a 4 °C y deja madurar al menos 4 horas.

# Por qué emulsionar en caliente
La grasa se dispersa mejor en caliente y forma gotas pequeñas; así el gelato queda más liso y cremoso.

# Errores comunes
- Agregar el estabilizante solo: forma grumos que no se disuelven.
- Saltarse la maduración: el gelato sale con menos cuerpo.' WHERE id = 402;
UPDATE lecciones SET modulo = 2, contenido = '# Objetivo
Mantecar la base y endurecerla para conservar una textura sedosa a -14 °C.

# Mantecación
La mantecadora congela la base mientras incorpora aire. El aire incorporado (overrun) en un gelato artesanal es moderado, lo que da una textura más densa que un helado industrial.

# Paso a paso
1. Mezcla la base madurada y viértela en la mantecadora fría.
2. Manteca hasta que salga con textura de crema firme, a -7/-9 °C aproximadamente.
3. Extrae rápido a la cubeta previamente congelada.
4. Lleva a abatidor o congelador muy frío hasta que el centro llegue a -14 °C.
5. Pasa a la vitrina.

# Por qué endurecer rápido
Mientras más rápido se congela el agua restante, más pequeños son los cristales de hielo. Cristales pequeños = textura sedosa.

# Errores comunes
- Dejar la cubeta fuera del frío al extraer: se derrite la superficie y luego cristaliza.
- Mantecar más de la cuenta: el gelato queda mantecoso y pierde aire.' WHERE id = 403;
UPDATE lecciones SET modulo = 2, contenido = '# Objetivo
Exhibir y servir el gelato con buena presentación y porciones parejas.

# Vitrina
- Temperatura de exhibición entre -12 y -14 °C
- Cubetas con tapa durante la noche
- Decoración simple con el ingrediente principal (pistacho, avellana)

# Paso a paso del servicio
1. Suaviza la superficie con la espátula antes de abrir.
2. Toma el gelato con la espátula en movimientos cortos, desde el borde hacia el centro.
3. Arma la porción en el cono o vaso presionando suavemente.
4. Limpia la espátula en agua fría entre sabores.
5. Rellena las zonas que se vacían para que la cubeta se vea pareja.

# Cómo calcular porciones
Pesa diez porciones servidas y calcula el promedio. Con ese dato puedes saber cuántas porciones rinde una cubeta y su costo.

# Errores comunes
- Usar cuchara de bolas: el gelato artesanal se trabaja mejor con espátula.
- Dejar la espátula en agua tibia: derrite el gelato y genera hielo.' WHERE id = 404;
UPDATE lecciones SET video = 'video_don_saco_roto_1' WHERE id = 403;
UPDATE lecciones SET titulo = 'Mantecación y Endurecimiento a -14°C' WHERE id = 403;
INSERT INTO preguntas (curso_id, numero, enunciado, opciones, respuesta_correcta) VALUES
    (4, 1, '¿Qué indica el PAC de un ingrediente?', 'Cuánto baja el punto de congelación
Cuánta grasa tiene
Su color
Cuánto endulza', 0),
    (4, 2, 'Si reemplazas parte de la sacarosa por dextrosa, el gelato queda:', 'Igual
Con más grasa
Más duro y más dulce
Más blando sin ser más dulce', 3),
    (4, 3, '¿Por qué se mezcla el estabilizante con el azúcar antes de agregarlo?', 'Para que pese más
Para endulzar más
Para que no forme grumos
Para darle color', 2),
    (4, 4, '¿Por qué conviene endurecer el gelato rápido después de mantecar?', 'No conviene
Para que los cristales de hielo sean pequeños
Para incorporar más aire
Para que sea más dulce', 1),
    (4, 5, '¿A qué temperatura se exhibe habitualmente el gelato en vitrina?', '-12 a -14 °C
-30 °C
4 a 6 °C
0 a 2 °C', 0);

-- ===================== Curso 5 =====================
INSERT INTO modulos (curso_id, numero, titulo) VALUES
    (5, 1, 'Material y estructura'),
    (5, 2, 'Modelado y acabado'),
    (5, 3, 'Montaje y logística');
UPDATE lecciones SET modulo = 1, contenido = '# Objetivo
Conocer cómo se comporta un chocolate amargo 72% cuando se usa como material estructural.

# El chocolate como material
Templado y cristalizado, el chocolate amargo es firme y resistente a la compresión, pero frágil a los golpes y a la flexión. Además se ablanda con el calor de las manos y de la sala. Por eso las piezas grandes se piensan como una construcción: bases anchas y piezas verticales gruesas.

# Factores que influyen
- Templado: un chocolate mal templado es blando y se deforma.
- Grosor: las paredes estructurales necesitan varios milímetros.
- Temperatura de la sala: idealmente 18–20 °C.

# Actividad
1. Funde y templa cobertura Ariba 72%.
2. Haz placas de 2, 4 y 6 mm de grosor.
3. Cuando cristalicen, apoya cada placa entre dos soportes y pon peso al centro.
4. Anota cuál resiste y cuál se quiebra.

# Errores comunes
- Diseñar piezas altas con bases angostas.
- Trabajar en una sala calurosa: las piezas se ablandan durante el montaje.' WHERE id = 501;
UPDATE lecciones SET modulo = 1, contenido = '# Objetivo
Moldear vigas y cilindros que sirvan de soporte para una pieza artística.

# Insumos y materiales
- Cobertura Ariba 72% templada
- Tubos de acetato o PVC forrados con acetato
- Moldes rectangulares o acetato doblado en forma de canal

# Paso a paso: cilindros
1. Forra el tubo con acetato y cierra con cinta.
2. Tapa un extremo y rellena con chocolate templado.
3. Escurre para dejar una pared de 4–5 mm o llena por completo si será un soporte macizo.
4. Deja cristalizar en frío y desmolda retirando el acetato.

# Paso a paso: vigas
1. Vierte chocolate templado en el molde rectangular.
2. Golpea para quitar burbujas y raspa la superficie.
3. Desmolda cuando esté completamente cristalizado.

# Errores comunes
- Desmoldar antes de tiempo: la pieza se deforma.
- Dejar burbujas: son puntos débiles donde la pieza se quiebra.' WHERE id = 502;
UPDATE lecciones SET modulo = 1, contenido = '# Objetivo
Unir piezas de chocolate de forma firme y rápida usando chocolate templado y frío.

# Cómo se pega el chocolate
Las piezas se unen con chocolate templado como "cemento". Para que la unión cristalice al instante, se enfría el punto de pegado con un spray de enfriamiento. Este choque de frío fija la pieza en segundos.

# Paso a paso
1. Lija o calienta apenas las superficies a unir para que queden planas.
2. Aplica chocolate templado en una de las caras.
3. Presenta la pieza en su lugar y sostenla.
4. Aplica el spray de enfriamiento en la unión durante unos segundos.
5. Suelta con cuidado y verifica que no se mueva.

# Seguridad
Usa el spray en un lugar ventilado y con guantes: el frío intenso puede quemar la piel. No lo apliques sobre la superficie visible de la pieza porque puede dejar marcas.

# Errores comunes
- Pegar superficies irregulares: la unión queda con huecos.
- Usar chocolate sin templar: la unión queda blanda y cede.' WHERE id = 503;
UPDATE lecciones SET modulo = 2, contenido = '# Objetivo
Modelar pétalos y hojas curvas de chocolate para decorar una pieza artística.

# Insumos y materiales
- Cobertura templada
- Tiras de acetato
- Cucharas o tubos para dar curvatura
- Hojas naturales limpias (opcional)

# Paso a paso: pétalos
1. Coloca una gota de chocolate templado sobre una tira de acetato.
2. Arrastra con el dedo o una cuchara para formar una lágrima fina.
3. Pon la tira dentro de un tubo o sobre una superficie curva.
4. Deja cristalizar y despega el acetato.
5. Arma la flor pegando los pétalos desde el centro hacia afuera.

# Paso a paso: hojas
1. Pinta el reverso de una hoja natural lavada y seca con chocolate templado.
2. Deja cristalizar sobre una superficie curva.
3. Despega la hoja natural con cuidado.

# Errores comunes
- Pétalos demasiado gruesos: se ven pesados.
- Despegar el acetato antes de que cristalice: el pétalo se rompe.' WHERE id = 504;
UPDATE lecciones SET modulo = 2, contenido = '# Objetivo
Lograr un acabado aterciopelado con pistola y manteca de cacao.

# Cómo funciona el efecto terciopelo
Se rocía una mezcla de chocolate y manteca de cacao fundida sobre una pieza muy fría. Las gotas finas se solidifican al tocar la superficie y forman una textura opaca y suave, como terciopelo.

# Insumos
- Mezcla de 50% cobertura y 50% manteca de cacao
- Pistola de pintura o aerógrafo para pastelería
- Pieza bien fría (de congelador)

# Paso a paso
1. Funde la mezcla y llévala a unos 35–40 °C.
2. Saca la pieza del frío justo antes de pintar.
3. Rocía a 30–40 cm de distancia con pasadas cortas y parejas.
4. Deja que la pieza vuelva lentamente a temperatura de sala.

# Errores comunes
- Pieza poco fría: la mezcla queda brillante en vez de aterciopelada.
- Rociar muy cerca: se forman gotas y chorreos.
- No limpiar la pistola al terminar: la manteca se solidifica y la tapa.' WHERE id = 505;
UPDATE lecciones SET modulo = 3, contenido = '# Objetivo
Diseñar y montar una pieza estable, cuidando el equilibrio y el centro de gravedad.

# Principios de estabilidad
- Base ancha y pesada: es lo que mantiene la pieza en pie.
- Peso hacia abajo: las piezas grandes y macizas van en la parte baja.
- Centro de gravedad sobre la base: si cae fuera, la pieza se vuelca.

# Paso a paso
1. Dibuja la pieza a escala, marcando alturas y pesos aproximados.
2. Monta primero la base y los soportes estructurales.
3. Agrega las piezas de mayor tamaño cerca del eje central.
4. Termina con las decoraciones livianas (pétalos, hojas).
5. Revisa la estabilidad empujando suavemente desde distintos ángulos.

# Prueba de equilibrio
Antes de pegar una pieza grande, preséntala sin pegar y observa si la estructura se inclina. Es más fácil corregir en ese momento que después.

# Errores comunes
- Empezar por las decoraciones.
- Concentrar el peso en un costado de la pieza.' WHERE id = 506;
UPDATE lecciones SET modulo = 3, contenido = '# Objetivo
Embalar y trasladar una pieza de chocolate a un evento sin daños.

# Preparación del embalaje
- Caja rígida más grande que la pieza en todos sus lados
- Base de la pieza fijada a una tabla con chocolate
- Relleno de goma espuma en las esquinas, sin tocar las decoraciones

# Paso a paso
1. Fija la base de la pieza a una tabla firme.
2. Introduce la tabla en la caja y asegúrala para que no se deslice.
3. Rotula la caja con "frágil" y una flecha indicando hacia arriba.
4. Transporta en un vehículo con aire acondicionado, nunca en el maletero al sol.
5. Lleva chocolate templado y spray de enfriamiento para reparaciones de último minuto.

# En el lugar del evento
Ubica la pieza lejos de focos de luz, ventanas soleadas y cocinas. El calor ablanda las uniones antes que el resto de la pieza.

# Errores comunes
- Trasladar la pieza sin fijarla: con el primer frenazo se cae.
- Exponerla a luz directa durante el evento.' WHERE id = 507;
UPDATE lecciones SET video = 'video_don_saco_roto_1' WHERE id = 502;
INSERT INTO preguntas (curso_id, numero, enunciado, opciones, respuesta_correcta) VALUES
    (5, 1, '¿Qué característica tiene una pieza de chocolate bien diseñada?', 'Base angosta y alta
Base ancha y peso hacia abajo
Paredes de 1 mm
Mucho peso arriba', 1),
    (5, 2, '¿Para qué se usa el spray de enfriamiento?', 'Para que la unión cristalice al instante
Para limpiar la pieza
Para templar
Para dar brillo', 0),
    (5, 3, '¿Qué produce el efecto terciopelo?', 'Pintar con colorante al agua
Hornear la pieza
Usar chocolate sin templar
Rociar mezcla de chocolate y manteca de cacao sobre una pieza muy fría', 3),
    (5, 4, '¿Por qué evitar burbujas al moldear vigas?', 'Porque dan brillo
No importa
Porque son puntos débiles
Porque cambian el sabor', 2),
    (5, 5, '¿Dónde conviene ubicar la pieza en el evento?', 'Bajo los focos
Lejos del calor y la luz directa
Al lado de la cocina
Junto a una ventana soleada', 1);

-- ===================== Curso 6 =====================
INSERT INTO modulos (curso_id, numero, titulo) VALUES
    (6, 1, 'Base y glaseado'),
    (6, 2, 'Técnicas de baño'),
    (6, 3, 'Porcionado');
UPDATE lecciones SET modulo = 1, contenido = '# Objetivo
Congelar y desmoldar entremets en moldes de silicona para que lleguen listos al glaseado.

# Por qué congelar
El glaseado espejo se aplica caliente sobre una superficie muy fría: el choque de temperatura hace que se fije en una capa fina y pareja. Además, un entremet congelado mantiene sus bordes definidos.

# Paso a paso
1. Monta el entremet de forma invertida: mousse en el molde, inserto al centro y base al final.
2. Alisa la base con una espátula para que quede plana.
3. Congela al menos 12 horas, idealmente en abatidor.
4. Para desmoldar, empuja la silicona desde abajo y despega por los bordes.
5. Vuelve a congelar el entremet desmoldado hasta el momento del glaseado.

# Cómo revisar
La superficie debe quedar lisa, sin burbujas ni marcas. Cualquier imperfección se notará a través del glaseado.

# Errores comunes
- Desmoldar antes de que esté completamente congelado: se deforman los bordes.
- Dejar el entremet fuera del frío antes de glasear: se forma condensación.' WHERE id = 601;
UPDATE lecciones SET modulo = 1, contenido = '# Objetivo
Comprender la fluidez del glaseado Mirall según su temperatura y prepararlo sin burbujas.

# Temperatura de uso
Un glaseado espejo se aplica tibio, normalmente entre 30 y 35 °C; consulta la ficha técnica del glaseado Mirall que uses. Más caliente, queda muy líquido y la capa es demasiado fina; más frío, queda grueso y se marcan las ondas.

# Paso a paso
1. Calienta el glaseado según las instrucciones, sin hervir.
2. Mezcla con mixer de inmersión inclinado y sumergido, sin levantarlo para no incorporar aire.
3. Pasa por colador fino.
4. Deja bajar a la temperatura de uso midiendo con termómetro.
5. Haz una prueba con el dorso de una cuchara fría: debe cubrir de forma pareja.

# Errores comunes
- Mixer fuera del líquido: se llena de burbujas que quedan en la superficie.
- Glasear "a ojo" sin termómetro.' WHERE id = 602;
UPDATE lecciones SET modulo = 2, contenido = '# Objetivo
Bañar un entremet con glaseado en cascada combinando dos colores.

# Insumos y materiales
- Entremet congelado sobre una rejilla elevada
- Bandeja debajo para recuperar glaseado
- Glaseado Mirall en dos colores, a temperatura de uso
- Espátula angular

# Paso a paso
1. Vierte el color base en una jarra.
2. Agrega el segundo color en un hilo sin mezclar, para que queden vetas.
3. Vierte desde el centro del entremet en espiral hacia el borde, en un solo movimiento continuo.
4. Pasa la espátula una sola vez por la superficie para retirar el exceso.
5. Deja escurrir 2 minutos y limpia la base con la espátula.
6. Traslada a la base de presentación.

# Recuperar el glaseado
El glaseado que cae a la bandeja se cuela y se reutiliza si no tiene restos de mousse.

# Errores comunes
- Detenerse a mitad del vertido: quedan marcas.
- Pasar la espátula varias veces: se pierden las vetas.' WHERE id = 603;
UPDATE lecciones SET modulo = 2, contenido = '# Objetivo
Decorar un entremet glaseado con crispy balls y pan de oro con una composición equilibrada.

# Principios de decoración
- Menos es más: el glaseado espejo ya es protagonista.
- Agrupar los elementos en un solo sector, no repartidos por toda la superficie.
- Usar números impares de elementos (3 o 5) para una composición más natural.

# Paso a paso
1. Espera a que el glaseado deje de estar pegajoso, sin que se descongele el centro.
2. Coloca las crispy balls con pinzas en un sector del borde.
3. Agrega pequeños trozos de pan de oro con la punta de un pincel seco.
4. Si usas fruta fresca, sécala antes para que no suelte agua.

# Errores comunes
- Tocar el glaseado con los dedos: deja huellas imposibles de borrar.
- Decorar con elementos húmedos: el glaseado se corre.' WHERE id = 604;
UPDATE lecciones SET modulo = 3, contenido = '# Objetivo
Cortar un entremet en porciones iguales tipo mini gateaux con cortes limpios.

# Insumos y materiales
- Entremet glaseado, semicongelado
- Cuchillo largo de hoja lisa
- Jarra con agua caliente y paño limpio
- Regla

# Paso a paso
1. Marca las porciones con la regla sin presionar.
2. Calienta el cuchillo en agua caliente y sécalo con el paño.
3. Corta en un solo movimiento firme de arriba hacia abajo.
4. Limpia y vuelve a calentar el cuchillo antes de cada corte.
5. Separa las porciones con una espátula y colócalas en sus bases individuales.

# Por qué semicongelado
Un entremet duro se quiebra y uno blando se aplasta. Semicongelado permite cortes rectos que muestran las capas internas.

# Errores comunes
- Serrucho con el cuchillo: el glaseado se arrastra sobre el corte.
- Cortar con el cuchillo mojado: deja gotas sobre el glaseado.' WHERE id = 605;
UPDATE lecciones SET video = 'video_don_saco_roto_1' WHERE id = 603;
INSERT INTO preguntas (curso_id, numero, enunciado, opciones, respuesta_correcta) VALUES
    (6, 1, '¿Por qué se glasea un entremet congelado?', 'Para que se derrita
No es necesario
Porque el choque de temperatura fija una capa fina y pareja
Para que el glaseado hierva', 2),
    (6, 2, '¿Cómo se usa el mixer para no generar burbujas?', 'Levantándolo a la superficie
Sumergido e inclinado
A máxima velocidad fuera del líquido
No se usa mixer', 1),
    (6, 3, 'Si el glaseado está demasiado frío al verterlo:', 'Queda grueso y se marcan ondas
Queda perfecto
Pierde el color
Queda muy líquido', 0),
    (6, 4, '¿Cuántas veces se pasa la espátula tras el vertido bicolor?', 'Tres veces
Hasta que se mezclen los colores
Nunca
Una sola vez', 3),
    (6, 5, '¿En qué estado conviene cortar el entremet?', 'Recién glaseado y tibio
Totalmente congelado
Semicongelado
A temperatura ambiente', 2);

-- ===================== Curso 7 =====================
INSERT INTO modulos (curso_id, numero, titulo) VALUES
    (7, 1, 'La crema base'),
    (7, 2, 'Aplicaciones'),
    (7, 3, 'Conservación');
UPDATE lecciones SET modulo = 1, contenido = '# Objetivo
Conocer cómo se comporta Bravo Crem al batirla y por qué sirve para rellenos de larga duración.

# Características
Bravo Crem es una crema para rellenos pensada para producción: mantiene su estructura al combinarse con ingredientes ácidos o tibios y tolera mejor los cambios de temperatura que una crema láctea. Revisa en la ficha técnica las indicaciones de batido y vida útil.

# Actividad de comparación
1. Bate 500 g de Bravo Crem fría hasta punto firme.
2. Bate 500 g de crema láctea en las mismas condiciones.
3. Anota el tiempo de batido y el volumen final de cada una.
4. Deja una porción de cada una 2 horas a temperatura de sala.
5. Compara cuál mantiene mejor la forma.

# Para qué la usarás
- Rellenos de tortas y pasteles de vitrina
- Base de mousses
- Postres en vaso de producción diaria

# Errores comunes
- Batir sin enfriar previamente la crema.
- Comparar productos batidos en condiciones distintas: la prueba deja de ser válida.' WHERE id = 701;
UPDATE lecciones SET modulo = 1, contenido = '# Objetivo
Integrar chocolate tibio y gelificantes a la crema sin formar grumos ni cortarla.

# El problema del contraste de temperatura
Si se agrega chocolate caliente a una crema fría, el chocolate se solidifica en pequeños trozos. Si se agrega gelatina fría, se forman hilos de gelatina. La clave es igualar temperaturas.

# Paso a paso: crema de chocolate
1. Funde el chocolate a 45 °C.
2. Agrega un tercio de la crema batida al chocolate y mezcla con energía (esto se llama "sacrificar" una parte).
3. Incorpora el resto de la crema en forma envolvente.

# Paso a paso: con gelatina
1. Hidrata la gelatina en agua fría y fúndela a 40–45 °C.
2. Mézclala con una pequeña parte de la preparación para atemperar.
3. Incorpora esa mezcla al resto de la crema.

# Errores comunes
- Chocolate demasiado caliente: derrite la crema batida.
- Gelatina directa sobre la crema fría: quedan hilos elásticos.' WHERE id = 702;
UPDATE lecciones SET modulo = 2, contenido = '# Objetivo
Preparar una mousse ligera de café y avellana usando Bravo Crem como base.

# Insumos (10 porciones)
- 400 g de Bravo Crem batida a punto letra
- 150 g de crema de avellana
- 10 g de café instantáneo disuelto en 20 ml de agua caliente
- 4 g de gelatina hidratada

# Paso a paso
1. Disuelve el café y agrega la gelatina hidratada para fundirla con el calor.
2. Mezcla el café con la crema de avellana hasta homogeneizar.
3. Agrega un tercio de la crema batida a esa mezcla para aligerarla.
4. Incorpora el resto de la crema en forma envolvente.
5. Llena vasos o moldes de inmediato, antes de que la gelatina empiece a cuajar.
6. Refrigera al menos 4 horas.

# Textura esperada
La mousse debe sentirse aireada y ligera, sin gusto a gelatina. Si queda dura, reduce la gelatina en la siguiente prueba.

# Errores comunes
- Mezclar con batidora: se pierde el aire.
- Esperar mucho para llenar los moldes: la mousse cuaja en el bol.' WHERE id = 703;
UPDATE lecciones SET modulo = 2, contenido = '# Objetivo
Montar postres en vaso y finger food con capas limpias y porciones iguales.

# Insumos y materiales
- Vasos transparentes de 120–150 ml
- Mangas con boquilla lisa
- Mousse, crema y un elemento crocante (galleta molida, crumble)
- Fruta o salsa para la capa superior

# Paso a paso
1. Calcula cuántos gramos de cada capa lleva un vaso y anótalo.
2. Pon el crocante en el fondo y compáctalo suavemente.
3. Llena la mousse con manga, apoyando la boquilla al centro.
4. Golpea el vaso contra un paño para nivelar.
5. Refrigera 20 minutos antes de la siguiente capa para que no se mezclen.
6. Termina con la decoración justo antes de exhibir.

# Consejo
Pesar las capas en vez de calcular "a ojo" permite que todos los vasos se vean iguales en vitrina y que el costo por unidad sea exacto.

# Errores comunes
- Ensuciar el borde interior del vaso: se nota desde afuera.
- Poner el crocante en contacto con la salsa mucho antes de servir: se humedece.' WHERE id = 704;
UPDATE lecciones SET modulo = 3, contenido = '# Objetivo
Envasar y conservar en frío los postres y rellenos para mantener su calidad y seguridad.

# Condiciones de conservación
- Refrigeración entre 2 y 4 °C
- Envases con tapa hermética para evitar olores y resecamiento
- Rotulado con nombre, fecha de elaboración y vida útil

# Paso a paso
1. Enfría los postres en refrigeración antes de taparlos, para no atrapar condensación.
2. Tapa cada envase y rotúlalo.
3. Ordena en la cámara: lo más antiguo adelante.
4. Registra la temperatura de la cámara al inicio y al final del día.

# Vida útil
La vida útil depende de todos los ingredientes del postre, no solo de la crema. Un postre con fruta fresca dura menos que uno solo con mousse. Define la vida útil de cada producto con pruebas propias.

# Errores comunes
- Tapar postres tibios: se forma agua dentro del envase.
- Guardar postres junto a alimentos de olor fuerte.' WHERE id = 705;
UPDATE lecciones SET video = 'video_don_saco_roto_1' WHERE id = 703;
INSERT INTO preguntas (curso_id, numero, enunciado, opciones, respuesta_correcta) VALUES
    (7, 1, '¿Qué ventaja tiene Bravo Crem frente a una crema láctea en rellenos?', 'No necesita frío
No se puede batir
Es más líquida
Mantiene mejor la estructura con ingredientes ácidos o tibios', 3),
    (7, 2, '¿Qué significa "sacrificar" una parte de la crema?', 'Batirla de más
Botarla
Mezclar una parte con energía para igualar texturas
Congelarla', 2),
    (7, 3, '¿Por qué se atempera la gelatina antes de agregarla a la crema fría?', 'No hace falta
Para que no forme hilos
Para que sea más dulce
Para darle color', 1),
    (7, 4, '¿Por qué se pesan las capas de un postre en vaso?', 'Para que todos se vean iguales y el costo sea exacto
Para que se mezclen
Para enfriarlo antes
No se pesan', 0),
    (7, 5, '¿Qué pasa si tapas un postre tibio?', 'Mejora el sabor
Nada
Dura más
Se forma agua dentro del envase', 3);

