
ALTER TABLE posts
    ADD timeOfPost TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ADD userID bigserial,
    ADD CONSTRAINT FK_user
        FOREIGN KEY (userID) REFERENCES users(id),
    ADD username VARCHAR(50);

ALTER TABLE users
    ADD email VARCHAR(100) UNIQUE,
    ADD timeOfJoin TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ADD password VARCHAR(100),
    ADD isTeam Boolean DEFAULT false;

create TABLE team (
    id bigserial PRIMARY KEY,
    userID bigserial,
    CONSTRAINT FK_user
        FOREIGN KEY (userID) REFERENCES users(id),
    username VARCHAR(50),
    role   VARCHAR(100)
);

INSERT INTO USERS (username, enabled, email, timeOfJoin, password, isTeam) VALUES
('RebeKahM', true, 'test1@test.com', NOW(), 'password1', true),
('HemaK', true, 'test2@test.com', '2022-05-08 14:30:45', 'password2', true),
('PeteB', true, 'test3@test.com', '2020-05-08 14:30:45', 'password3', true),
('CamMc', true, 'test4@test.com', '2021-05-08 14:30:45', 'password4', true),
('JohnD', true, 'test5@test.com', '2019-05-08 14:30:45', 'password5', false),
('JaneD', true, 'test6@test.com', '2018-05-08 14:30:45', 'password6', false),
('Valeriia', true, 'test7@test,com', '2023-01-15 09:20:30', 'password7', true);


INSERT INTO team ( userID, username) SELECT id, username FROM users WHERE isTeam = true;
UPDATE team SET role = 'role1' WHERE id = 1;
UPDATE team SET role = 'role2' WHERE id = 2;
UPDATE team SET role = 'role3' WHERE id = 3;
UPDATE team SET role = 'role4' WHERE id = 4;
UPDATE team SET role = 'role4' WHERE id = 5;

INSERT INTO posts (content, timeOfPost, userID, username) VALUES
                                                    ('Hello World!', '2023-10-01 10:00:00', (SELECT id FROM users WHERE username = 'RebeKahM'), 'RebeKahM'),
                                                    ('This is my first post.', '2023-10-02 11:30:00', (SELECT id FROM users WHERE username = 'HemaK'), 'HemaK'),
                                                    ('Enjoying the platform so far.', '2023-10-03 09:15:00', (SELECT id FROM users WHERE username = 'PeteB'), 'PeteB'),
                                                    ('Looking forward to connecting with everyone!', '2023-10-04 14:45:00', (SELECT id FROM users WHERE username = 'CamMc'), 'CamMc'),
                                                    ('Happy to be here!', '2023-10-05 16:20:00', (SELECT id FROM users WHERE username = 'JohnD'), 'JohnD'),
                                                    ('Excited to share my thoughts.', '2023-10-06 12:10:00', (SELECT id FROM users WHERE username = 'JaneD'), 'JaneD'),
                                                    ('Just joined the community!', '2023-10-07 08:55:00',(SELECT id FROM users WHERE username = 'RebeKahM'), 'RebeKahM'),
                                                    ('Loving the features so far.', '2023-10-08 13:40:00', (SELECT id FROM users WHERE username = 'HemaK'), 'HemaK'),
                                                    ('Can''t wait to see what''s next.', '2023-10-09 15:25:00', (SELECT id FROM users WHERE username = 'PeteB'), 'PeteB'),
                                                    ('Feeling inspired today!', '2023-10-10 10:05:00', (SELECT id FROM users WHERE username = 'CamMc'), 'CamMc'),
                                                    ('Sharing my first thoughts here.', '2023-10-11 11:50:00', (SELECT id FROM users WHERE username = 'JohnD'), 'JohnD');









