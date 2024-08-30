-- Depends on users.sql, threads.sql and images.sql

INSERT INTO answers (id, user_id, thread_id, body)
VALUES (1, 2, 2, 'Off topic');

INSERT INTO answers (id, user_id, thread_id, body)
VALUES (2, 2, 3, 'Wrong');

INSERT INTO answers (id, user_id, thread_id, body)
VALUES (3, 1, 3, 'Correct and with images');

UPDATE threads SET correct = 3 WHERE id = 3;

INSERT INTO answer_attachments (answer_id, image_id)
VALUES (3, 1);
