CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(36) PRIMARY KEY,
    username VARCHAR(20) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    is_admin INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS expenses (
    id VARCHAR(36) PRIMARY KEY,
    value DOUBLE NOT NULL,
    transaction_date DATE NOT NULL,
    category VARCHAR(20) NOT NULL,
    description VARCHAR(100),
    user_id VARCHAR(36),
    FOREIGN KEY (user_id) REFERENCES users(id)
);