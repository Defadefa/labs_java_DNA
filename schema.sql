-- Схема БД лаб 2 (создаётся Hibernate, файл для отчёта и PgAdmin)
-- club_users: пользователи клуба
-- tournaments: турниры
-- tournament_participants: участники турниров (M2M)
-- games: партии

CREATE TABLE IF NOT EXISTS club_users (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN','MANAGER','MEMBER')),
    rating INTEGER CHECK (rating IS NULL OR rating >= 0),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    join_date DATE
);

CREATE TABLE IF NOT EXISTS tournaments (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'PLANNED'
        CHECK (status IN ('PLANNED','IN_PROGRESS','FINISHED'))
);

CREATE TABLE IF NOT EXISTS tournament_participants (
    tournament_id BIGINT NOT NULL REFERENCES tournaments(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES club_users(id) ON DELETE CASCADE,
    PRIMARY KEY (tournament_id, user_id)
);

CREATE TABLE IF NOT EXISTS games (
    id BIGSERIAL PRIMARY KEY,
    white_id BIGINT NOT NULL REFERENCES club_users(id),
    black_id BIGINT NOT NULL REFERENCES club_users(id),
    tournament_id BIGINT NOT NULL REFERENCES tournaments(id) ON DELETE CASCADE,
    result VARCHAR(20) NOT NULL CHECK (result IN ('WHITE_WIN','BLACK_WIN','DRAW')),
    date DATE,
    CHECK (white_id <> black_id)
);
