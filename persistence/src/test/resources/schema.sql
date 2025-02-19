CREATE SEQUENCE IF NOT EXISTS images_id_seq AS BIGINT START WITH 100 INCREMENT BY 1 NO MINVALUE NO MAXVALUE;
CREATE SEQUENCE IF NOT EXISTS users_id_seq AS BIGINT START WITH 100 INCREMENT BY 1 NO MINVALUE NO MAXVALUE;
CREATE SEQUENCE IF NOT EXISTS tags_id_seq AS BIGINT START WITH 100 INCREMENT BY 1 NO MINVALUE NO MAXVALUE;
CREATE SEQUENCE IF NOT EXISTS communities_id_seq AS BIGINT START WITH 100 INCREMENT BY 1 NO MINVALUE NO MAXVALUE;
CREATE SEQUENCE IF NOT EXISTS threads_id_seq AS BIGINT START WITH 100 INCREMENT BY 1 NO MINVALUE NO MAXVALUE;
CREATE SEQUENCE IF NOT EXISTS answers_id_seq AS BIGINT START WITH 100 INCREMENT BY 1 NO MINVALUE NO MAXVALUE;
CREATE SEQUENCE IF NOT EXISTS articles_id_seq AS BIGINT START WITH 100 INCREMENT BY 1 NO MINVALUE NO MAXVALUE;
CREATE SEQUENCE IF NOT EXISTS thread_reports_id_seq AS BIGINT START WITH 100 INCREMENT BY 1 NO MINVALUE NO MAXVALUE;
CREATE SEQUENCE IF NOT EXISTS answer_reports_id_seq AS BIGINT START WITH 100 INCREMENT BY 1 NO MINVALUE NO MAXVALUE;
CREATE SEQUENCE IF NOT EXISTS article_reports_id_seq AS BIGINT START WITH 100 INCREMENT BY 1 NO MINVALUE NO MAXVALUE;

CREATE TABLE IF NOT EXISTS images
(
    id      BIGINT PRIMARY KEY DEFAULT NEXTVAL('images_id_seq'),
    content bytea NOT NULL
);

CREATE TABLE IF NOT EXISTS languages
(
    id       BIGSERIAL PRIMARY KEY,
    language VARCHAR(10) UNIQUE
);

CREATE TABLE IF NOT EXISTS users
(
    id          BIGINT PRIMARY KEY DEFAULT NEXTVAL('users_id_seq'),
    email       VARCHAR(255) UNIQUE NOT NULL,
    password    VARCHAR(255)        NOT NULL,
    image_id    BIGINT              NULL,
    language_id BIGINT              NOT NULL DEFAULT 1,

    FOREIGN KEY (image_id) REFERENCES images (id) ON DELETE SET NULL ON UPDATE RESTRICT,
    FOREIGN KEY (language_id) REFERENCES languages (id) ON DELETE RESTRICT ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS email_validation
(
    user_id    BIGINT PRIMARY KEY,
    token      VARCHAR(255) NOT NULL,
    created_at TIMESTAMP(0) WITHOUT TIME ZONE DEFAULT NOW(),

    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS roles
(
    id   BIGSERIAL PRIMARY KEY,
    role VARCHAR(255) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS user_roles
(
    user_id BIGINT,
    role_id BIGINT,

    PRIMARY KEY (role_id, user_id),
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (role_id) REFERENCES roles (id) ON DELETE CASCADE ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS communities
(
    id              BIGINT PRIMARY KEY DEFAULT NEXTVAL('communities_id_seq'),
    user_id         BIGINT NULL,
    image_id        BIGINT NULL,
    community       VARCHAR(255) UNIQUE,
    description     TEXT NOT NULL,
    created_at      TIMESTAMP(0) WITHOUT TIME ZONE DEFAULT NOW(),
    is_closed       BOOLEAN NOT NULL DEFAULT FALSE,

    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE SET NULL ON UPDATE RESTRICT,
    FOREIGN KEY (image_id) REFERENCES images (id) ON DELETE SET NULL ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS community_users
(
    community_id  BIGINT NOT NULL,
    user_id       BIGINT NOT NULL,

    PRIMARY KEY (community_id, user_id),
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (community_id) REFERENCES communities (id) ON DELETE CASCADE ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS threads
(
    id              BIGINT PRIMARY KEY DEFAULT NEXTVAL('threads_id_seq'),
    user_id         BIGINT       NOT NULL,
    community_id    BIGINT       NULL,
    title           VARCHAR(255) NOT NULL,
    body            TEXT         NOT NULL,
    created_at      TIMESTAMP(0) WITHOUT TIME ZONE DEFAULT NOW(),
    correct         BIGINT                         DEFAULT NULL,

    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (community_id) REFERENCES communities (id) ON DELETE SET NULL ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS answers
(
    id         BIGINT PRIMARY KEY DEFAULT NEXTVAL('answers_id_seq'),
    user_id    BIGINT NOT NULL,
    thread_id  BIGINT NOT NULL,
    body       TEXT   NOT NULL,
    level      BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(0) WITHOUT TIME ZONE DEFAULT NOW(),

    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (thread_id) REFERENCES threads (id) ON DELETE CASCADE ON UPDATE RESTRICT
);

-- The table is regenerated on each test, so we can assume that the constraint does not exist.
-- BEGIN;
-- ALTER TABLE threads DROP CONSTRAINT IF EXISTS thread_correct_foreign;
ALTER TABLE threads
    ADD CONSTRAINT thread_correct_foreign FOREIGN KEY (correct) REFERENCES answers (id) ON DELETE
        SET NULL ON UPDATE RESTRICT;
-- COMMIT;

CREATE TABLE IF NOT EXISTS articles
(
    id           BIGINT PRIMARY KEY DEFAULT NEXTVAL('articles_id_seq'),
    user_id      BIGINT       NOT NULL,
    title        VARCHAR(255) NOT NULL,
    body         TEXT         NOT NULL,
    community_id BIGINT       NOT NULL,
    created_at   TIMESTAMP(0) WITHOUT TIME ZONE DEFAULT NOW(),

    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (community_id) REFERENCES communities (id) ON DELETE CASCADE ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS tags
(
    id  BIGINT PRIMARY KEY DEFAULT NEXTVAL('tags_id_seq'),
    tag VARCHAR(255) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS thread_tags
(
    thread_id BIGINT,
    tag_id    BIGINT,

    PRIMARY KEY (thread_id, tag_id),
    FOREIGN KEY (thread_id) REFERENCES threads (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (tag_id) REFERENCES tags (id) ON DELETE CASCADE ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS thread_attachments
(
    thread_id BIGINT,
    image_id  BIGINT,

    PRIMARY KEY (thread_id, image_id),
    FOREIGN KEY (thread_id) REFERENCES threads (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (image_id) REFERENCES images (id) ON DELETE RESTRICT ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS community_tags
(
    community_id   BIGINT NOT NULL,
    tag_id         BIGINT NOT NULL,

    PRIMARY KEY (community_id, tag_id),
    FOREIGN KEY (community_id) REFERENCES communities (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (tag_id) REFERENCES tags (id) ON DELETE CASCADE ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS answer_attachments
(
    answer_id BIGINT,
    image_id  BIGINT,

    PRIMARY KEY (answer_id, image_id),
    FOREIGN KEY (answer_id) REFERENCES answers (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (image_id) REFERENCES images (id) ON DELETE RESTRICT ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS article_tags
(
    article_id BIGINT NOT NULL,
    tag_id     BIGINT NOT NULL,

    PRIMARY KEY (article_id, tag_id),
    FOREIGN KEY (article_id) REFERENCES articles (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (tag_id) REFERENCES tags (id) ON DELETE CASCADE ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS article_attachments
(
    article_id BIGINT NOT NULL,
    image_id   BIGINT NOT NULL,

    PRIMARY KEY (article_id, image_id),
    FOREIGN KEY (article_id) REFERENCES articles (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (image_id) REFERENCES images (id) ON DELETE RESTRICT ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS thread_closed
(
    thread_id BIGINT PRIMARY KEY,

    FOREIGN KEY (thread_id) REFERENCES threads (id) ON DELETE CASCADE ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS answer_upvotes
(
    user_id   BIGINT,
    answer_id BIGINT,

    PRIMARY KEY (user_id, answer_id),
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (answer_id) REFERENCES answers (id) ON DELETE CASCADE ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS report_status
(
    id     BIGSERIAL PRIMARY KEY,
    status VARCHAR(16) UNIQUE
);

CREATE TABLE IF NOT EXISTS thread_reports
(
    id            BIGINT PRIMARY KEY DEFAULT NEXTVAL('thread_reports_id_seq'),
    user_id       BIGINT,
    thread_id     BIGINT,
    report_reason VARCHAR(255) NOT NULL,
    report_status BIGINT,
    created_at    TIMESTAMP(0) WITHOUT TIME ZONE DEFAULT NOW(),

    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (report_status) REFERENCES report_status (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (thread_id) REFERENCES threads (id) ON DELETE CASCADE ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS answer_reports
(
    id            BIGINT PRIMARY KEY DEFAULT NEXTVAL('answer_reports_id_seq'),
    user_id       BIGINT,
    answer_id     BIGINT,
    report_reason VARCHAR(255) NOT NULL,
    report_status BIGINT,
    created_at    TIMESTAMP(0) WITHOUT TIME ZONE DEFAULT NOW(),

    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (report_status) REFERENCES report_status (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (answer_id) REFERENCES answers (id) ON DELETE CASCADE ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS article_reports
(
    id            BIGINT PRIMARY KEY DEFAULT NEXTVAL('article_reports_id_seq'),
    user_id       BIGINT,
    article_id    BIGINT,
    report_reason VARCHAR(255) NOT NULL,
    report_status BIGINT,
    created_at    TIMESTAMP(0) WITHOUT TIME ZONE DEFAULT NOW(),

    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (report_status) REFERENCES report_status (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (article_id) REFERENCES articles (id) ON DELETE CASCADE ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS answer_hidden
(
    answer_id BIGINT PRIMARY KEY,

    FOREIGN KEY (answer_id) REFERENCES answers (id) ON DELETE CASCADE ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS thread_hidden
(
    thread_id BIGINT PRIMARY KEY,

    FOREIGN KEY (thread_id) REFERENCES threads (id) ON DELETE CASCADE ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS article_hidden
(
    article_id BIGINT PRIMARY KEY,

    FOREIGN KEY (article_id) REFERENCES articles (id) ON DELETE CASCADE ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS answer_replies
(
    parent_id BIGINT NOT NULL,
    reply_id  BIGINT NOT NULL,

    PRIMARY KEY(reply_id),
    FOREIGN KEY (parent_id) REFERENCES answers (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (reply_id) REFERENCES answers (id) ON DELETE CASCADE ON UPDATE RESTRICT
);

CREATE VIEW threads_view AS
WITH answers_data AS (
    SELECT t.id AS thread_id,
        COALESCE(COUNT(DISTINCT a.id) FILTER (WHERE ah.answer_id IS NULL AND a.level = 0), 0) AS counted,
        EXTRACT(DAY FROM (NOW() - t.created_at)) AS age
    FROM threads t
        LEFT JOIN answers a ON t.id = a.thread_id
        LEFT JOIN answer_hidden ah ON a.id = ah.answer_id
    GROUP BY t.id
)
SELECT t.id,
    t.title,
    t.body,
    t.created_at,
    t.user_id,
    (tc.thread_id IS NOT NULL) AS is_closed,
    (th.thread_id IS NOT NULL) AS is_hidden,
    ad.counted AS answer_count,
    (CASE WHEN cah.answer_id IS NULL THEN correct END) AS correct,
    t.community_id,
    CAST((((1 + ad.counted * 2.0) / (1 + ad.age * 1.5)) * 1000) AS BIGINT) AS popularity
FROM threads t
    JOIN answers_data ad ON t.id = ad.thread_id
    LEFT JOIN thread_closed tc ON t.id = tc.thread_id
    LEFT JOIN thread_hidden th ON t.id = th.thread_id
    LEFT JOIN answer_hidden cah ON t.correct = cah.answer_id
GROUP BY t.id,
    ad.counted,
    ad.age,
    tc.thread_id,
    th.thread_id,
    cah.answer_id;

CREATE VIEW answers_view AS
SELECT a.*,
    ar.parent_id AS parent_id,
    (ah.answer_id IS NOT NULL) AS is_hidden,
    COALESCE(COUNT(DISTINCT au.user_id), 0) AS votes_count,
    COALESCE(COUNT(DISTINCT ar2.reply_id), 0) AS replies_count
FROM answers a
    LEFT JOIN answer_upvotes au ON au.answer_id = a.id
    LEFT JOIN answer_hidden ah ON ah.answer_id = a.id
    LEFT JOIN answer_replies ar ON ar.reply_id = a.id
    LEFT JOIN answer_replies ar2 ON ar2.parent_id = a.id
GROUP BY a.id,
    ah.answer_id,
    ar.parent_id;

CREATE VIEW articles_view AS
SELECT a.*,
    (ah.article_id IS NOT NULL) AS is_hidden
FROM articles a
    LEFT JOIN article_hidden ah ON a.id = ah.article_id
GROUP BY a.id,
    ah.article_id;

CREATE VIEW communities_view AS
SELECT c.*,
    COALESCE(COUNT(cu.user_id), 0) AS follower_count,
    (
        SELECT COUNT(*)
        FROM threads
        WHERE community_id = c.id
            AND id NOT IN (SELECT thread_id FROM thread_hidden)
    ) AS thread_count,
    (
        SELECT COUNT(*)
        FROM articles
        WHERE community_id = c.id
            AND id NOT IN (SELECT article_id FROM article_hidden)
    ) AS article_count
FROM communities c
    LEFT JOIN community_users cu ON cu.community_id = c.id
GROUP BY c.id;

CREATE VIEW user_scores AS
WITH evaluated_score AS (
    SELECT u.id AS user_id,
        COALESCE(SUM(a.votes_count) - 1 + (
            SELECT COUNT(t.correct) * 2
            FROM answers a
                JOIN threads t ON t.correct = a.id
            WHERE a.user_id = u.id
        ), 0) AS score
    FROM users u
        LEFT JOIN answers_view a ON a.user_id = u.id
    GROUP BY u.id
)
SELECT u.id AS user_id,
    s.score AS score,
    ROW_NUMBER() OVER () AS position
FROM users u
    JOIN evaluated_score s ON s.user_id = u.id
GROUP BY u.id,
    s.score
ORDER BY score DESC;
