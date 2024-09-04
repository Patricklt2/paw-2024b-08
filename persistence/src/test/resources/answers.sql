-- Depends on users.sql, threads.sql and images.sql

INSERT INTO answers (id, user_id, thread_id, body, created_at)
VALUES (1, 2, 2, 'Off topic', '1970-01-01 00:00:00');

INSERT INTO answers (id, user_id, thread_id, body, created_at)
VALUES (2, 2, 3, 'Wrong', '1970-01-01 00:00:00');

INSERT INTO answers (id, user_id, thread_id, body, created_at)
VALUES (3, 1, 3, 'Correct and with images', '1970-01-01 00:00:00');

UPDATE threads SET correct = 3 WHERE id = 3;

INSERT INTO answer_attachments (answer_id, image_id)
VALUES (3, 1);
