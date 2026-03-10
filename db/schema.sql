CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(64) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS media (
    id SERIAL PRIMARY KEY,
    creator_user_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    media_type VARCHAR(16) NOT NULL CHECK (media_type IN ('MOVIE','SERIES','GAME')),
    release_year INT,
    age_restriction INT,
    genres TEXT NOT NULL,
    avg_score NUMERIC(3,2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS ratings (
    id SERIAL PRIMARY KEY,
    media_id INT NOT NULL REFERENCES media(id) ON DELETE CASCADE,
    user_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    stars INT NOT NULL CHECK (stars BETWEEN 1 AND 5),
    comment TEXT,
    confirmed BOOLEAN NOT NULL DEFAULT FALSE,
    likes INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (media_id, user_id)
);

CREATE TABLE IF NOT EXISTS favorites (
    user_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    media_id INT NOT NULL REFERENCES media(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    PRIMARY KEY (user_id, media_id)
);

-- One like per user per rating (spec: "1 like per rating")
CREATE TABLE IF NOT EXISTS rating_likes (
    user_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    rating_id INT NOT NULL REFERENCES ratings(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, rating_id)
);

CREATE OR REPLACE VIEW leaderboard AS
SELECT u.username, COUNT(r.id) AS rating_count
FROM users u
LEFT JOIN ratings r ON r.user_id = u.id
GROUP BY u.username
ORDER BY rating_count DESC;