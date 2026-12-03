-- M12: datos visuales más variados para la pantalla de cursos.
-- (V2 no se modifica: Flyway exige que las migraciones aplicadas queden intactas.)

-- Ratings distintos por curso (antes solo había 5.0, 4.9 y 4.8)
UPDATE cursos SET rating = 4.9 WHERE id = 1;
UPDATE cursos SET rating = 4.6 WHERE id = 2;
UPDATE cursos SET rating = 4.8 WHERE id = 3;
UPDATE cursos SET rating = 4.4 WHERE id = 4;
UPDATE cursos SET rating = 5.0 WHERE id = 5;
UPDATE cursos SET rating = 4.7 WHERE id = 6;
UPDATE cursos SET rating = 4.3 WHERE id = 7;

-- Portadas propias en lugar de fotos de recetas reutilizadas (las imágenes ya existen en la app)
UPDATE cursos SET imagen = 'curso_gelato_orasi' WHERE id = 4;
UPDATE cursos SET imagen = 'curso_mousse_bravocrem' WHERE id = 7;

-- El badge "30% OFF" del curso 5 ahora tiene un precio original real (9.990 ≈ 14.290 - 30%)
UPDATE cursos SET precio_original = 14290 WHERE id = 5;
