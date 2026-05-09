CREATE TABLE IF NOT EXISTS app_users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(160) UNIQUE NOT NULL,
    password VARCHAR(120) NOT NULL,
    area VARCHAR(120) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    role VARCHAR(30) NOT NULL
);

CREATE TABLE IF NOT EXISTS pickup_request (
    id BIGSERIAL PRIMARY KEY,
    resident_id BIGINT NOT NULL,
    resident_name VARCHAR(120) NOT NULL,
    address VARCHAR(255) NOT NULL,
    area VARCHAR(120) NOT NULL,
    waste_type VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    scheduled_date DATE NOT NULL,
    time_slot VARCHAR(40) NOT NULL,
    assigned_route VARCHAR(160),
    assigned_collector VARCHAR(120),
    estimated_weight_kg INTEGER,
    notes TEXT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS notification (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(140) NOT NULL,
    message TEXT NOT NULL,
    read_flag BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP
);
