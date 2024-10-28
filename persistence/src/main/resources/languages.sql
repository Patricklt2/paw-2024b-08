INSERT INTO languages (id, language) VALUES (1,'es') ON CONFLICT DO NOTHING;
INSERT INTO languages (id, language) VALUES (2,'en') ON CONFLICT DO NOTHING;