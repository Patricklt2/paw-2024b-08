-- Depends on users.sql, threads.sql, images.sql and reports.sql

INSERT INTO answers (id, user_id, thread_id, body, created_at)
VALUES (1, 2, 2, 'Off topic', '1970-01-01 00:00:00');

INSERT INTO answer_reports (id, user_id, answer_id, report_reason, report_status, created_at)
VALUES (1, 1, 1, 'Real spam', 2, '1970-01-01 00:00:00');

INSERT INTO answer_hidden (answer_id)
VALUES (1);

INSERT INTO answers (id, user_id, thread_id, body, created_at)
VALUES (2, 2, 3, 'Wrong', '1970-01-01 00:00:00');

INSERT INTO answer_reports (id, user_id, answer_id, report_reason, report_status, created_at)
VALUES (2, 1, 2, 'Also spam', 1, '1970-01-01 00:00:00');

INSERT INTO answers (id, user_id, thread_id, body, created_at)
VALUES (3, 1, 3, 'Correct and with images', '1970-01-01 00:00:01');

UPDATE threads SET correct = 3 WHERE id = 3;

INSERT INTO answer_attachments (answer_id, image_id)
VALUES (3, 1);

INSERT INTO answer_reports (id, user_id, answer_id, report_reason, report_status, created_at)
VALUES (3, 3, 3, 'Im BOTTI :]', 3, '1970-01-01 00:00:00');

INSERT INTO answer_upvotes (user_id, answer_id)
VALUES (1, 3);

INSERT INTO answer_upvotes (user_id, answer_id)
VALUES (2, 3);

INSERT INTO answers (id, user_id, thread_id, body, created_at)
VALUES (4, 2, 3, 'Yay!', '1970-01-01 00:00:02');

INSERT INTO answer_replies (parent_id, reply_id, level)
VALUES (3, 4, 1);
