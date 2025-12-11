ALTER TABLE users
    RENAME COLUMN timeOfJoin to time_of_join;
ALTER TABLE users
    RENAME COLUMN isTeam to is_team;
ALTER TABLE users
    ADD first_name VARCHAR(100),
    ADD last_name VARCHAR(100),
    ADD picture VARCHAR(100);

INSERT INTO USERS (username, enabled, email, time_of_join, password, is_team, first_name, last_name, picture) VALUES
('RebeKahM321', true, 'test11@test.com', NOW(), 'password1', true, 'Rebekah', 'McNair', 'rebekah.png'),
('HemaK321', true, 'test12@test.com', '2022-05-08 14:30:45', 'password2', true, 'Hema', 'Kasin', 'hemalata.png' ),
('PeteB321', true, 'test13@test.com', '2020-05-08 14:30:45', 'password3', true, 'Pete', 'Brown', 'pete.png'),
('CamMc321', true, 'test14@test.com', '2021-05-08 14:30:45', 'password4', true, 'Cam', 'McGaughey', 'cam.png'),
('JohnD321', true, 'test15@test.com', '2019-05-08 14:30:45', 'password5', false, 'John', 'Doe', 'john.png'),
('JaneD321', true, 'test16@test.com', '2018-05-08 14:30:45', 'password6', false, 'Jane', 'Doe', 'jane.png'),
('Valeriia321', true, 'test17@test,com', '2023-01-15 09:20:30', 'password7', true, 'Valeriia', 'Rut', 'val.png');
