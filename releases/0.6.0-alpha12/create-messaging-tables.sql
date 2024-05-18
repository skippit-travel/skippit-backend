-- Create msg_conversation table
create table msg_conversation (
    id              BIGINT NOT NULL PRIMARY KEY,
    participant1_fk BIGINT CONSTRAINT fkfr0g6jlwjd058b87la3yix93x REFERENCES skp_user,
    participant2_fk BIGINT CONSTRAINT fkinutqpi9asle4e9gbs95e9bu0 REFERENCES skp_user,
    inserted_at     TIMESTAMP(6),
    updated_at      TIMESTAMP(6)
);

CREATE INDEX msg_conversation_id_idx ON msg_conversation (id);
CREATE INDEX msg_conversation_participant1_fk_idx ON msg_conversation (participant1_fk);
CREATE INDEX msg_conversation_participant2_fk_idx ON msg_conversation (participant2_fk);

CREATE SEQUENCE msg_conversation_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- Create msg_message table
create table msg_message (
    id              BIGINT NOT NULL PRIMARY KEY,
    content         TEXT,
    inserted_at     TIMESTAMP(6),
    status          VARCHAR(255),
    conversation_fk BIGINT CONSTRAINT fkjjru9yuggdu2b5x52u8c4thm2 REFERENCES msg_conversation,
    sender_fk       BIGINT CONSTRAINT fkaqcp6l91lrp3ygxxrgwf64xjg REFERENCES skp_user
);

CREATE INDEX msg_message_id_idx ON msg_message (id);
CREATE INDEX msg_message_sender_fk_idx ON msg_message (sender_fk);
CREATE INDEX msg_message_conversation_fk_idx ON msg_message (conversation_fk);

CREATE SEQUENCE msg_message_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- Alter skp_order table
ALTER TABLE skp_order
    ADD COLUMN conversation_fk BIGINT,
    ADD CONSTRAINT fk_order_conversation
        FOREIGN KEY (conversation_fk) REFERENCES msg_conversation(id);