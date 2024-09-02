-- Depends on users.sql, tags.sql and images.sql

INSERT INTO threads (id, user_id, title, body, created_at)
VALUES (1, 1, 'No answer', 'Body', '1970-01-01 00:00:00');

INSERT INTO threads (id, user_id, title, body, created_at)
VALUES (2, 1, '1 answer', 'Body', '1970-01-01 00:00:00');

INSERT INTO thread_tags (thread_id, tag_id)
VALUES (2, 1);

INSERT INTO threads (id, user_id, title, body, created_at)
VALUES (3, 1, '2 answers and 1 correct', 'Body with images and tags', '1970-01-01 00:00:00');

INSERT INTO thread_attachments (thread_id, image_id)
VALUES (3, 1);

INSERT INTO thread_tags (thread_id, tag_id)
VALUES (3, 1);

INSERT INTO thread_tags (thread_id, tag_id)
VALUES (3, 2);
