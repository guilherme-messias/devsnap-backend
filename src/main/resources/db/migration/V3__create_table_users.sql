CREATE TABLE users
(
    id                   UUID         NOT NULL,
    name                 VARCHAR(120) NOT NULL,
    email                VARCHAR(120) NOT NULL,
    password_hash        VARCHAR(120) NOT NULL,
    hashed_refresh_token VARCHAR(255),
    role                 VARCHAR(120) NOT NULL,
    created_at           TIMESTAMP(6) WITHOUT TIME ZONE,
    updated_at           TIMESTAMP(6) WITHOUT TIME ZONE,
    CONSTRAINT pk_users PRIMARY KEY (id)
);

ALTER TABLE users
    ADD CONSTRAINT uc_users_email UNIQUE (email);