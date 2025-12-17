
CREATE TABLE messages (
    id SERIAL PRIMARY KEY,
    server_ip VARCHAR(50),
    port INT,
	message TEXT,
	client_ip VARCHAR(50),
	created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);





