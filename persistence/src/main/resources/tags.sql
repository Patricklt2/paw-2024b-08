-- TAGS GENERICOS --
INSERT INTO tags (tag)
VALUES ('INFO'), -- Software engineering Career
       ('Y1'),  -- Year 1
       ('Y2'),  -- Year 2
       ('Y3'),  -- Year 3
       ('Y4'),  -- Year 4
       ('Y5'),  -- Year 5
       ('INGR'), -- Ingreso
       ('GEN') -- General
ON CONFLICT (tag) DO UPDATE SET tag = EXCLUDED.tag;

-- TAGS INFORMATICA --
INSERT INTO tags (tag)
VALUES
    ('31.08'),  -- Sistemas
    ('72.03'),  -- Intro Info
    ('93.26'),  -- Análisis I
    ('93.58'),  -- Álgebra
    ('94.24'),  -- Metodología
    ('72.31'),  -- PI
    ('93.28'),  -- Análisis II
    ('93.41'),  -- Física I
    ('93.59'),  -- Mate Discreta
    ('12.09'),  -- Química
    ('72.32'),  -- XML
    ('72.33'),  -- POO
    ('93.35'),  -- Lógica
    ('93.43'),  -- Física III
    ('72.08'),  -- Arqui
    ('72.34'),  -- EDA
    ('93.24'),  -- Proba
    ('93.42'),  -- Física II
    ('72.11'),  -- SO
    ('72.35'),  -- Software I
    ('72.36'),  -- HCI
    ('72.37'),  -- Base de Datos I
    ('72.07'),  -- Protos
    ('72.38'),  -- PAW
    ('72.39'),  -- TLA
    ('93.07'),  -- Métodos Numéricos
    ('94.21'),  -- Formación General I
    ('94.51'),  -- Inglés I
    ('61.23'),  -- Economía
    ('61.32'),  -- Derecho
    ('72.40'),  -- Software II
    ('72.41'),  -- Base de Datos II
    ('72.42'),  -- POD
    ('93.75'),  -- MNA
    ('72.25'),  -- Simulación
    ('72.27'),  -- SIA
    ('72.43'),  -- Gestión de Proyectos
    ('72.44'),  -- Criptografía
    ('12.83'),  -- Seguridad Ocupacional
    ('72.20'),  -- Redes
    ('72.45'),  -- Proyecto Final
    ('72.98'),  -- Práctica Laboral
    ('94.23'),  -- Formación General III
    ('94.52')   -- Inglés II
ON CONFLICT (tag) DO UPDATE SET tag = EXCLUDED.tag;

-- TAGS INFORMATICA // HIERACHY --

INSERT INTO tag_hierarchy (tag_id, category_id)
VALUES
    ((SELECT id FROM tags WHERE tag = 'Y1'), (SELECT id FROM tags WHERE tag = 'INFO')),
    ((SELECT id FROM tags WHERE tag = 'Y2'), (SELECT id FROM tags WHERE tag = 'INFO')),
    ((SELECT id FROM tags WHERE tag = 'Y3'), (SELECT id FROM tags WHERE tag = 'INFO')),
    ((SELECT id FROM tags WHERE tag = 'Y4'), (SELECT id FROM tags WHERE tag = 'INFO')),
    ((SELECT id FROM tags WHERE tag = 'Y5'), (SELECT id FROM tags WHERE tag = 'INFO')),
    ((SELECT id FROM tags WHERE tag = '94.51'), (SELECT id FROM tags WHERE tag = 'GEN')),
    ((SELECT id FROM tags WHERE tag = '94.52'), (SELECT id FROM tags WHERE tag = 'GEN'))
    ON CONFLICT DO NOTHING;

-- Year 1 (semesters 1 and 2)
INSERT INTO tag_hierarchy (tag_id, category_id)
VALUES
    ((SELECT id FROM tags WHERE tag = '31.08'), (SELECT id FROM tags WHERE tag = 'Y1')),  -- Sistemas
    ((SELECT id FROM tags WHERE tag = '72.03'), (SELECT id FROM tags WHERE tag = 'Y1')),  -- Intro Info
    ((SELECT id FROM tags WHERE tag = '93.26'), (SELECT id FROM tags WHERE tag = 'Y1')),  -- Análisis I
    ((SELECT id FROM tags WHERE tag = '93.58'), (SELECT id FROM tags WHERE tag = 'Y1')),  -- Álgebra
    ((SELECT id FROM tags WHERE tag = '94.24'), (SELECT id FROM tags WHERE tag = 'Y1')),  -- Metodología
    ((SELECT id FROM tags WHERE tag = '72.31'), (SELECT id FROM tags WHERE tag = 'Y1')),  -- PI
    ((SELECT id FROM tags WHERE tag = '93.28'), (SELECT id FROM tags WHERE tag = 'Y1')),  -- Análisis II
    ((SELECT id FROM tags WHERE tag = '93.41'), (SELECT id FROM tags WHERE tag = 'Y1')),  -- Física I
    ((SELECT id FROM tags WHERE tag = '93.59'), (SELECT id FROM tags WHERE tag = 'Y1'))  -- Mate Discreta
    ON CONFLICT DO NOTHING;

-- Year 2 (semesters 3 and 4)
INSERT INTO tag_hierarchy (tag_id, category_id)
VALUES
    ((SELECT id FROM tags WHERE tag = '12.09'), (SELECT id FROM tags WHERE tag = 'Y2')),  -- Química
    ((SELECT id FROM tags WHERE tag = '72.32'), (SELECT id FROM tags WHERE tag = 'Y2')),  -- XML
    ((SELECT id FROM tags WHERE tag = '72.33'), (SELECT id FROM tags WHERE tag = 'Y2')),  -- POO
    ((SELECT id FROM tags WHERE tag = '93.35'), (SELECT id FROM tags WHERE tag = 'Y2')),  -- Lógica
    ((SELECT id FROM tags WHERE tag = '72.08'), (SELECT id FROM tags WHERE tag = 'Y2')),  -- Arqui
    ((SELECT id FROM tags WHERE tag = '72.34'), (SELECT id FROM tags WHERE tag = 'Y2')),  -- EDA
    ((SELECT id FROM tags WHERE tag = '93.24'), (SELECT id FROM tags WHERE tag = 'Y2')),  -- Proba
    ((SELECT id FROM tags WHERE tag = '93.43'), (SELECT id FROM tags WHERE tag = 'Y2')),  -- Fisica III
    ((SELECT id FROM tags WHERE tag = '93.42'), (SELECT id FROM tags WHERE tag = 'Y2'))  -- Física II
    ON CONFLICT DO NOTHING;

-- Year 3 (semesters 5 and 6)
INSERT INTO tag_hierarchy (tag_id, category_id)
VALUES
    ((SELECT id FROM tags WHERE tag = '72.11'), (SELECT id FROM tags WHERE tag = 'Y3')),  -- SO
    ((SELECT id FROM tags WHERE tag = '72.35'), (SELECT id FROM tags WHERE tag = 'Y3')),  -- Software I
    ((SELECT id FROM tags WHERE tag = '72.36'), (SELECT id FROM tags WHERE tag = 'Y3')),  -- HCI
    ((SELECT id FROM tags WHERE tag = '72.37'), (SELECT id FROM tags WHERE tag = 'Y3')),  -- Base de Datos I
    ((SELECT id FROM tags WHERE tag = '72.07'), (SELECT id FROM tags WHERE tag = 'Y3')),  -- Protos
    ((SELECT id FROM tags WHERE tag = '72.38'), (SELECT id FROM tags WHERE tag = 'Y3')),  -- PAW
    ((SELECT id FROM tags WHERE tag = '72.39'), (SELECT id FROM tags WHERE tag = 'Y3')),  -- TLA
    ((SELECT id FROM tags WHERE tag = '93.07'), (SELECT id FROM tags WHERE tag = 'Y3'))  -- Métodos Numéricos
    ON CONFLICT DO NOTHING;

-- Year 4 (semesters 7 and 8)
INSERT INTO tag_hierarchy (tag_id, category_id)
VALUES
    ((SELECT id FROM tags WHERE tag = '94.21'), (SELECT id FROM tags WHERE tag = 'Y4')),  -- Formación General I
    ((SELECT id FROM tags WHERE tag = '61.23'), (SELECT id FROM tags WHERE tag = 'Y4')),  -- Economía
    ((SELECT id FROM tags WHERE tag = '61.32'), (SELECT id FROM tags WHERE tag = 'Y4')),  -- Derecho
    ((SELECT id FROM tags WHERE tag = '72.40'), (SELECT id FROM tags WHERE tag = 'Y4')),  -- Software II
    ((SELECT id FROM tags WHERE tag = '72.41'), (SELECT id FROM tags WHERE tag = 'Y4')),  -- Base de Datos II
    ((SELECT id FROM tags WHERE tag = '72.42'), (SELECT id FROM tags WHERE tag = 'Y4')),  -- POD
    ((SELECT id FROM tags WHERE tag = '93.75'), (SELECT id FROM tags WHERE tag = 'Y4')),  -- MNA
    ((SELECT id FROM tags WHERE tag = '72.25'), (SELECT id FROM tags WHERE tag = 'Y4')),  -- Simulación
    ((SELECT id FROM tags WHERE tag = '72.27'), (SELECT id FROM tags WHERE tag = 'Y4')),  -- SIA
    ((SELECT id FROM tags WHERE tag = '72.43'), (SELECT id FROM tags WHERE tag = 'Y4')),  -- Gestión de Proyectos
    ((SELECT id FROM tags WHERE tag = '72.44'), (SELECT id FROM tags WHERE tag = 'Y4'))  -- Criptografía
    ON CONFLICT DO NOTHING;

-- Year 5 (semesters 9 and 10)
INSERT INTO tag_hierarchy (tag_id, category_id)
VALUES
    ((SELECT id FROM tags WHERE tag = '12.83'), (SELECT id FROM tags WHERE tag = 'Y5')),  -- Seguridad Ocupacional
    ((SELECT id FROM tags WHERE tag = '72.20'), (SELECT id FROM tags WHERE tag = 'Y5')),  -- Redes
    ((SELECT id FROM tags WHERE tag = '72.45'), (SELECT id FROM tags WHERE tag = 'Y5')),  -- Proyecto Final
    ((SELECT id FROM tags WHERE tag = '72.98'), (SELECT id FROM tags WHERE tag = 'Y5')),  -- Práctica Laboral
    ((SELECT id FROM tags WHERE tag = '94.23'), (SELECT id FROM tags WHERE tag = 'Y5'))  -- Formación General III
    ON CONFLICT DO NOTHING;
