-- Depends on communities.sql, users.sql, tags.sql, images.sql and reports.sql

INSERT INTO threads (id, user_id, title, body, created_at)
VALUES (1, 1, 'No answer', 'Body', '1970-01-01 00:00:00');

INSERT INTO thread_reports (id, user_id, thread_id, report_reason, report_status, created_at)
VALUES (1, 1, 1, 'Just testing', 1, '1970-01-01 00:00:00');

INSERT INTO thread_reports (id, user_id, thread_id, report_reason, report_status, created_at)
VALUES (2, 3, 1, 'Im Botti', 3, '1970-01-01 00:00:00');

INSERT INTO threads (id, user_id, title, body, created_at)
VALUES (2, 1, '1 answer', 'Body', '1970-01-01 00:00:00');

INSERT INTO thread_tags (thread_id, tag_id)
VALUES (2, 1);

INSERT INTO thread_reports (id, user_id, thread_id, report_reason, report_status, created_at)
VALUES (3, 3, 2, 'I will bring chaos to this world', 3, '1970-01-01 00:00:00');

INSERT INTO threads (id, user_id, title, body, created_at, community_id)
VALUES (3, 1, '2 answers and 1 correct', 'Body with images and tags', '1970-01-01 00:00:01', 2);

INSERT INTO thread_attachments (thread_id, image_id)
VALUES (3, 1);

INSERT INTO thread_tags (thread_id, tag_id)
VALUES (3, 1);

INSERT INTO thread_tags (thread_id, tag_id)
VALUES (3, 2);

INSERT INTO thread_reports (id, user_id, thread_id, report_reason, report_status, created_at)
VALUES (4, 3, 3, 'Seek and destroy every post', 3, '1970-01-01 00:00:00');

INSERT INTO threads (id, user_id, title, body, created_at)
VALUES (4, 2, '1 answer = 1 pushup', 'Please help me do my homework', '1970-01-01 00:00:01');

INSERT INTO thread_reports (id, user_id, thread_id, report_reason, report_status, created_at)
VALUES (5, 3, 4, 'Until no one remains', 1, '1970-01-01 00:00:01');

INSERT INTO thread_reports (id, user_id, thread_id, report_reason, report_status, created_at)
VALUES (6, 1, 4, 'Real spam', 2, '1970-01-01 00:00:01');

INSERT INTO thread_hidden (thread_id)
VALUES (4);
