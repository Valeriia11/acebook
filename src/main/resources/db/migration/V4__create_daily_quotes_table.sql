CREATE TABLE IF NOT EXISTS daily_quotes (
id BIGSERIAL PRIMARY KEY,
text VARCHAR(255) NOT NULL
);

-- базовые цитаты для тестовой БД
INSERT INTO daily_quotes (text) VALUES
('Stay positive, keep going!'),
('Every day is a new beginning.'),
('You are stronger than you think.');