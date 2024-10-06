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