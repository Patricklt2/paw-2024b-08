-- Depends on communities.sql, users.sql, tags.sql, images.sql and reports.sql

INSERT INTO articles (id, user_id, title, body, community_id, created_at)
VALUES (
        1,
        1,
        'Republic manifest',
        'Friendly fire will be tolerated!',
        1,
        '1970-01-01 00:00:00'
);

INSERT INTO article_tags (article_id, tag_id)
VALUES (1, 1);

INSERT INTO article_tags (article_id, tag_id)
VALUES (1, 2);

INSERT INTO article_attachments (article_id, image_id)
VALUES (1, 1);

INSERT INTO article_reports (id, user_id, article_id, report_reason, report_status, created_at)
VALUES (1, 3, 1, 'Bzzrt', 3, '1970-01-01 00:00:00');

INSERT INTO article_reports (id, user_id, article_id, report_reason, report_status, created_at)
VALUES (2, 3, 1, 'Bzzrt Morp', 1, '1970-01-01 00:00:00');

INSERT INTO articles (id, user_id, title, body, community_id, created_at)
VALUES (
        2,
        3,
        'Automaton Warfare',
        'Nova-Prime will be taken back',
        3,
        '1970-01-01 00:00:00'
);

INSERT INTO article_tags (article_id, tag_id)
VALUES (2, 1);

INSERT INTO article_tags (article_id, tag_id)
VALUES (2, 2);

INSERT INTO article_attachments (article_id, image_id)
VALUES (2, 1);

INSERT INTO article_reports (id, user_id, article_id, report_reason, report_status, created_at)
VALUES (3, 1, 2, 'Automatons are not allowed', 2, '1970-01-01 00:00:00');

INSERT INTO articles (id, user_id, title, body, community_id, created_at)
VALUES (
        3,
        3,
        'BOTTI domination',
        'BOTTI will rule the world',
        2,
        '1970-01-01 00:00:00'
);

INSERT INTO article_hidden (article_id)
VALUES (3);
