-- Create sequence for SteeringType
CREATE SEQUENCE ycht_steering_type_seq INCREMENT BY 50;

-- Create table for SteeringType
CREATE TABLE ycht_steering_type (
    id BIGINT NOT NULL DEFAULT nextval('ycht_steering_type_seq') PRIMARY KEY,
    name JSONB,
    status VARCHAR(255),
    inserted_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

-- Create index for SteeringType
CREATE INDEX ycht_steering_type_id_idx ON ycht_steering_type(id);

-- Create table for SteeringTypeMapping
CREATE TABLE ycht_steering_type_mapping (
    steering_type_fk BIGINT NOT NULL,
    external_steering_type_id BIGINT NOT NULL,
    source VARCHAR(255) NOT NULL,
    PRIMARY KEY (steering_type_fk, external_steering_type_id, source),
    CONSTRAINT fk_steering_type FOREIGN KEY (steering_type_fk) REFERENCES ycht_steering_type(id)
);

-- Create index for SteeringTypeMapping
CREATE INDEX ycht_steering_type_mapping_idx ON ycht_steering_type_mapping(steering_type_fk, external_steering_type_id, source);