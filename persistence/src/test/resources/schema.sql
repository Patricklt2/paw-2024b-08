CREATE TABLE IF NOT EXISTS images
(
    id      SERIAL PRIMARY KEY,
    content bytea NOT NULL
);

CREATE TABLE IF NOT EXISTS users
(
    id       SERIAL PRIMARY KEY,
    email    VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255)        NOT NULL,
    image_id BIGINT NULL,

    FOREIGN KEY (image_id) REFERENCES images (id) ON DELETE SET NULL ON UPDATE RESTRICT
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
    id   SERIAL PRIMARY KEY,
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

CREATE TABLE IF NOT EXISTS threads
(
    id         SERIAL PRIMARY KEY,
    user_id    BIGINT       NOT NULL,
    title      VARCHAR(255) NOT NULL,
    body       TEXT         NOT NULL,
    created_at TIMESTAMP(0) WITHOUT TIME ZONE DEFAULT NOW(),
    correct    BIGINT                         DEFAULT NULL,

    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS answers
(
    id         SERIAL PRIMARY KEY,
    user_id    BIGINT NOT NULL,
    thread_id  BIGINT NOT NULL,
    body       TEXT   NOT NULL,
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

CREATE TABLE IF NOT EXISTS tags
(
    id  SERIAL PRIMARY KEY,
    tag VARCHAR(255) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS tag_hierarchy
(
    tag_id      BIGINT,
    category_id BIGINT,

    PRIMARY KEY (tag_id, category_id),
    FOREIGN KEY (tag_id) REFERENCES tags (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (category_id) REFERENCES tags (id) ON DELETE CASCADE ON UPDATE RESTRICT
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

CREATE TABLE IF NOT EXISTS answer_attachments
(
    answer_id BIGINT,
    image_id  BIGINT,

    PRIMARY KEY (answer_id, image_id),
    FOREIGN KEY (answer_id) REFERENCES answers (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (image_id) REFERENCES images (id) ON DELETE RESTRICT ON UPDATE RESTRICT
);

-- CREATE INDEX IF NOT EXISTS threads_idx_english
-- ON threads
-- USING GIN (to_tsvector('english', title || ' ' || body));

-- CREATE INDEX IF NOT EXISTS threads_idx_spanish
-- ON threads
-- USING GIN (to_tsvector('spanish', title || ' ' || body));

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
    id     SERIAL PRIMARY KEY,
    status VARCHAR(16) UNIQUE
);

CREATE TABLE IF NOT EXISTS thread_reports
(
    id            SERIAL PRIMARY KEY,
    user_id       BIGINT,
    thread_id     BIGINT,
    report_reason VARCHAR(255),
    report_status BIGINT NOT NULL,
    created_at    TIMESTAMP(0) WITHOUT TIME ZONE DEFAULT NOW(),

    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (report_status) REFERENCES report_status (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (thread_id) REFERENCES threads (id) ON DELETE CASCADE ON UPDATE RESTRICT
);

CREATE TABLE IF NOT EXISTS answer_reports
(
    id            SERIAL PRIMARY KEY,
    user_id       BIGINT,
    answer_id     BIGINT,
    report_reason VARCHAR(255),
    report_status BIGINT NOT NULL,
    created_at    TIMESTAMP(0) WITHOUT TIME ZONE DEFAULT NOW(),

    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (report_status) REFERENCES report_status (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (answer_id) REFERENCES answers (id) ON DELETE CASCADE ON UPDATE RESTRICT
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

CREATE TABLE IF NOT EXISTS answer_replies
(
    id        SERIAL PRIMARY KEY,
    parent_id BIGINT NOT NULL,
    reply_id  BIGINT NOT NULL,

    FOREIGN KEY (parent_id) REFERENCES answers (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    FOREIGN KEY (reply_id) REFERENCES answers (id) ON DELETE CASCADE ON UPDATE RESTRICT,
    UNIQUE (parent_id, reply_id)
);
