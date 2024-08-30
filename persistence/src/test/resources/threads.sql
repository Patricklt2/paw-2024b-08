-- Depends on users.sql and images.sql

INSERT INTO threads (id, user_id, title, body)
VALUES (1, 1, 'No answer', 'Body');

INSERT INTO threads (id, user_id, title, body)
VALUES (2, 1, '1 answer', 'Body');

INSERT INTO threads (id, user_id, title, body)
VALUES (3, 1, '1 answer and 1 correct', 'Body with images');

INSERT INTO thread_attachments (thread_id, image_id)
VALUES (3, 1);
