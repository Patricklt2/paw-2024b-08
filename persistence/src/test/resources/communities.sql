-- Depends on users.sql, images.sql and tags.sql

INSERT INTO communities (id, user_id, image_id, community, description, created_at)
VALUES (
        1,
        1,
        1,
        'Helldivers',
        'For the republic!',
        '1970-01-01 00:00:00'
    );

INSERT INTO community_tags (community_id, tag_id)
VALUES (1, 1);

INSERT INTO community_tags (community_id, tag_id)
VALUES (1, 2);

INSERT INTO community_users (community_id, user_id)
VALUES (1, 1);

INSERT INTO communities (id, user_id, image_id, community, description, created_at)
VALUES (
        2,
        1,
        1,
        'Terminids',
        'Bzzzzzzt!',
        '1970-01-01 00:00:00'
    );

INSERT INTO community_tags (community_id, tag_id)
VALUES (2, 1);

INSERT INTO community_tags (community_id, tag_id)
VALUES (2, 2);

INSERT INTO communities (id, user_id, image_id, community, description, created_at, is_closed)
VALUES (
        3,
        1,
        1,
        'Automatons',
        'Meep Morp Zirp Robot!',
        '1970-01-01 00:00:00',
        TRUE
    );

INSERT INTO community_tags (community_id, tag_id)
VALUES (3, 1);

INSERT INTO community_tags (community_id, tag_id)
VALUES (3, 2);
