-- Tạo schema collector
CREATE SCHEMA collector;

-- Raw events từ OJ
CREATE TABLE collector.usage_event (
       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
       user_id UUID NOT NULL,
       problem_id UUID,
       event_type VARCHAR(50) NOT NULL, -- SUBMIT, LOGIN, VIEW_PROBLEM, LOGOUT, ...
       metadata JSONB,                  -- thêm dữ liệu thô như source code, language, result...
       created_at TIMESTAMP DEFAULT NOW(),
       deleted_at TIMESTAMP
);

CREATE INDEX idx_usage_event_user_id ON collector.usage_event(user_id);
CREATE INDEX idx_usage_event_event_type ON collector.usage_event(event_type);

-- Các hành vi khác (non-submit)
CREATE TABLE collector.activity_log (
        id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
        user_id UUID NOT NULL,
        action VARCHAR(100) NOT NULL,  -- VIEW_PROBLEM_DETAIL, COMMENT, LIKE, ...
        target_id UUID,                -- id của đối tượng nếu có (vd: problem_id)
        metadata JSONB,
        created_at TIMESTAMP DEFAULT NOW(),
        deleted_at TIMESTAMP
);

CREATE INDEX idx_activity_log_user_id ON collector.activity_log(user_id);

-- Theo dõi đồng bộ (job log)
CREATE TABLE collector.sync_job (
        id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
        source VARCHAR(50) NOT NULL,        -- "OJ", "Kafka", ...
        status VARCHAR(20) NOT NULL,        -- SUCCESS, FAILED, RUNNING
        message TEXT,
        started_at TIMESTAMP DEFAULT NOW(),
        finished_at TIMESTAMP
);