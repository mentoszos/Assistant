-- PostgreSQL：预约记录表（与 PgVector 共用同一库，需先建库 campus_oracle 并启用 vector/hstore/uuid-ossp 扩展）
CREATE TABLE IF NOT EXISTS booking_record (
    id              BIGSERIAL PRIMARY KEY,
    user_id          VARCHAR(64) NOT NULL,
    venue_id         VARCHAR(64) NOT NULL,
    date             VARCHAR(32) NOT NULL,
    time_slot         VARCHAR(32) NOT NULL,
    table_id         VARCHAR(32),
    external_booking_id VARCHAR(128),
    status           VARCHAR(32) NOT NULL DEFAULT 'CREATED',
    created_at       TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_booking_record_user_id ON booking_record (user_id);
CREATE INDEX IF NOT EXISTS idx_booking_record_status ON booking_record (user_id, status);
