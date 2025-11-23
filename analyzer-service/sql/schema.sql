CREATE SCHEMA analyzer;

-- Tổng hợp theo user
CREATE TABLE analyzer.user_summary (
           id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
           user_id UUID NOT NULL,
           total_submission INT DEFAULT 0,
           accepted_submission INT DEFAULT 0,
           success_rate FLOAT DEFAULT 0,
           favorite_lang VARCHAR(50),
           skill_level VARCHAR(50),            -- BEGINNER, INTERMEDIATE, ADVANCED
           last_active TIMESTAMP,
           updated_at TIMESTAMP DEFAULT NOW(),
           deleted_at TIMESTAMP
);

CREATE INDEX idx_user_summary_user_id ON analyzer.user_summary(user_id);

-- Tổng hợp theo problem
CREATE TABLE analyzer.problem_stats (
            id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
            problem_id UUID NOT NULL,
            total_attempts INT DEFAULT 0,
            accepted_count INT DEFAULT 0,
            difficulty_score FLOAT DEFAULT 0,   -- ML model có thể gán độ khó
            last_updated TIMESTAMP DEFAULT NOW(),
            deleted_at TIMESTAMP
);

CREATE INDEX idx_problem_stats_problem_id ON analyzer.problem_stats(problem_id);

-- Log job phân tích
CREATE TABLE analyzer.analysis_job (
            id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
            job_type VARCHAR(50) NOT NULL,      -- DAILY_ANALYSIS, RETRAIN_MODEL, ...
            status VARCHAR(20) NOT NULL,        -- PENDING, SUCCESS, FAILED
            message TEXT,
            started_at TIMESTAMP DEFAULT NOW(),
            finished_at TIMESTAMP
);