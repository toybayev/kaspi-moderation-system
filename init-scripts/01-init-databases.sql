-- Создание баз данных

CREATE DATABASE client_db;

CREATE DATABASE moderation_db;

CREATE DATABASE appeals_db;

CREATE DATABASE appeal_handler_db;

\c client_db;



CREATE TABLE clients (
    id BIGSERIAL PRIMARY KEY,
    client_id VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(200) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    vip_status BOOLEAN DEFAULT false,
    risk_level VARCHAR(20) DEFAULT 'low',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_client_id ON clients(client_id);
CREATE INDEX idx_email ON clients(email);

INSERT INTO clients (client_id, name, email, phone, vip_status, risk_level) VALUES
('C001', 'Иван Иванов', 'ivan@example.com', '+77001234567', true, 'low'),
('C002', 'Мария Петрова', 'maria@example.com', '+77007654321', false, 'low'),
('C003', 'Алексей Сидоров', 'alex@example.com', '+77009876543', false, 'medium'),
('C004', 'Анна Ковалева', 'anna@example.com', '+77005551234', true, 'low'),
('C005', 'Дмитрий Смирнов', 'dmitry@example.com', '+77004443322', false, 'high');

\c moderation_db;



-- CREATE TABLE processed_events (
--     event_id VARCHAR(100) PRIMARY KEY,
--     client_id VARCHAR(50) NOT NULL,
--     category VARCHAR(50) NOT NULL,
--     processed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
--     status VARCHAR(50) NOT NULL,
--     rejection_reason VARCHAR(500)
-- );



CREATE TABLE processed_events (
    id SERIAL PRIMARY KEY ,
    event_id VARCHAR(100) ,
    appeal_id varchar(100),
    processed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);


CREATE INDEX idx_processed_at ON processed_events(processed_at);

-- CREATE TABLE active_appeals (
--     id BIGSERIAL PRIMARY KEY,
--     appeal_id VARCHAR(100) UNIQUE NOT NULL,
--     event_id VARCHAR(100) NOT NULL,
--     client_id VARCHAR(50) NOT NULL,
--     category VARCHAR(50) NOT NULL,
--     subject VARCHAR(500),
--     description TEXT,
--     status VARCHAR(50) DEFAULT 'ACTIVE',
--     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
--     closed_at TIMESTAMP
-- );

CREATE TABLE active_appeals (
    id BIGSERIAL PRIMARY KEY,
    appeal_id VARCHAR(100) UNIQUE NOT NULL,
    client_id VARCHAR(50) NOT NULL,
    category VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


-- CREATE INDEX idx_event_id ON active_appeals(event_id);

\c appeals_db;


CREATE TABLE approved_appeals (
    id BIGSERIAL PRIMARY KEY,
    event_id VARCHAR(100) UNIQUE NOT NULL,
    appeal_id VARCHAR(100) NOT NULL,
    client_id VARCHAR(50) NOT NULL,
    category VARCHAR(50) NOT NULL,
    subject VARCHAR(500),
    description TEXT,
    priority VARCHAR(20),
    
    -- Обогащенные данные из Service-2
    client_name VARCHAR(200),
    client_email VARCHAR(100),
    client_phone VARCHAR(20),
    vip_status BOOLEAN,
    risk_level VARCHAR(20),
    
    -- Метаданные
    created_at TIMESTAMP,
    approved_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(50) DEFAULT 'PENDING',
    assigned_to VARCHAR(100),
    resolved_at TIMESTAMP
);

CREATE INDEX idx_client_id ON approved_appeals(client_id);
CREATE INDEX idx_category ON approved_appeals(category);
CREATE INDEX idx_status ON approved_appeals(status);
CREATE INDEX idx_created_at ON approved_appeals(created_at);
CREATE INDEX idx_event_id ON approved_appeals(event_id);


\c appeal_handler_db;

CREATE TABLE IF NOT EXISTS approved_appeals (
    id BIGSERIAL PRIMARY KEY,

    event_id           VARCHAR(64)  NOT NULL,
    appeal_id          VARCHAR(64)  NOT NULL,
    client_id          VARCHAR(64)  NOT NULL,

    category           VARCHAR(64)  NOT NULL,
    description        TEXT,

    moderation_status  VARCHAR(32)  NOT NULL,
    moderation_reason  TEXT,

    moderated_at       TIMESTAMP,
    moderated_by       VARCHAR(128),

    received_at        TIMESTAMP NOT NULL DEFAULT NOW(),

    CONSTRAINT uk_approved_appeals_event_id UNIQUE (event_id)
);
