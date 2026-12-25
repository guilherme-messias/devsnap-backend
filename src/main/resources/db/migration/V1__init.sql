CREATE TABLE episodes
(
    id     UUID NOT NULL,
    status VARCHAR(255),
    CONSTRAINT pk_episodes PRIMARY KEY (id)
);