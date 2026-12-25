CREATE TABLE focus_sessions
(
    id        UUID NOT NULL,
    ai_status VARCHAR(255),
    CONSTRAINT pk_focus_sessions PRIMARY KEY (id)
);