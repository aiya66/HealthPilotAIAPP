CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(36) PRIMARY KEY,
    username VARCHAR(64) UNIQUE NOT NULL,
    password_hash VARCHAR(256) NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS user_sessions (
    token VARCHAR(128) PRIMARY KEY,
    user_id VARCHAR(36) REFERENCES users(id),
    expires_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS health_records (
    id SERIAL PRIMARY KEY,
    user_id VARCHAR(36) REFERENCES users(id),
    module VARCHAR(32) NOT NULL,
    payload JSONB NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_health_records_user_time
    ON health_records(user_id, created_at DESC);

INSERT INTO users (id, username, password_hash, created_at)
VALUES
    ('demo-user-1', 'demo', 'demo_password_hash', NOW()),
    ('demo-user-2', 'guest', 'guest_password_hash', NOW())
ON CONFLICT (username) DO NOTHING;

INSERT INTO health_records (user_id, module, payload, created_at)
VALUES
    (
        'demo-user-1',
        'DIET',
        '{"summary":"早餐：燕麦+牛奶","calorie":320,"tags":["高纤维","低脂"]}',
        NOW() - INTERVAL '1 day'
    ),
    (
        'demo-user-1',
        'EXERCISE',
        '{"summary":"跑步25分钟","calorie":210,"steps":3800,"posture_score":92}',
        NOW() - INTERVAL '20 hours'
    ),
    (
        'demo-user-1',
        'SLEEP',
        '{"summary":"深睡2小时10分钟","score":86,"sleep_time":"22:40"}',
        NOW() - INTERVAL '12 hours'
    ),
    (
        'demo-user-2',
        'INTERVENTION',
        '{"summary":"低盐饮食提醒","risk_level":"low","plan":"午后步行15分钟"}',
        NOW() - INTERVAL '6 hours'
    )
ON CONFLICT DO NOTHING;
