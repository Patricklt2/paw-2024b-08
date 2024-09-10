INSERT INTO roles (role) VALUES ('USER') ON CONFLICT DO NOTHING;
INSERT INTO roles (role) VALUES ('ADMIN') ON CONFLICT DO NOTHING;


SELECT title, ts_rank_cd(to_tsvector('english', title || ' ' || body), query) AS RANK
                FROM threads, to_tsquery('english', 'asd:* | ayu:*') query
                WHERE query @@ to_tsvector('english', title || ' ' || body)
                ORDER BY RANK DESC
                 LIMIT 10;