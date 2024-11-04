-- Depends on roles.sql, images.sql and languages.sql

INSERT INTO users (id, email, password, image_id)
VALUES (
        1,
        'user@itba.edu.ar',
        '123',
        1
    );

INSERT INTO user_roles (user_id, role_id)
VALUES (1, 1);

INSERT INTO user_roles (user_id, role_id)
VALUES (1, 2);

INSERT INTO users (id, email, password)
VALUES (
        2,
        'bot@itba.edu.ar',
        '123'
    );

INSERT INTO user_roles (user_id, role_id)
VALUES (2, 3);

INSERT INTO users (id, email, password)
VALUES (
        3,
        'botti@itba.edu.ar',
        '123'
    );
