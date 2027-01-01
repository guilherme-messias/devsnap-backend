CREATE TABLE stacks
(
    id         UUID         NOT NULL,
    user_id    UUID         NOT NULL,
    name       VARCHAR(120) NOT NULL,
    created_at TIMESTAMP(6) WITHOUT TIME ZONE,
    updated_at TIMESTAMP(6) WITHOUT TIME ZONE,
    CONSTRAINT pk_stacks PRIMARY KEY (id)
);

ALTER TABLE stacks
    ADD CONSTRAINT FK_STACKS_ON_USER FOREIGN KEY (user_id) REFERENCES users (id);