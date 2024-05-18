-- Alter msg_conversation table
ALTER TABLE msg_conversation
    ADD COLUMN last_message_fk BIGINT,
    ADD CONSTRAINT fk_conversation_last_message
        FOREIGN KEY (last_message_fk) REFERENCES msg_message(id);

CREATE INDEX msg_conversation_last_message_fk_idx ON msg_conversation (last_message_fk);