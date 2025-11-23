
CREATE SCHEMA recommender;

-- Lưu gợi ý cho từng user
CREATE TABLE recommender.recommendation_result (
       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
       user_id UUID NOT NULL,
       problem_id UUID NOT NULL,
       score FLOAT DEFAULT 0,              -- Mức độ phù hợp
       algorithm VARCHAR(50),              -- e.g. "COLLAB_FILTERING", "CONTENT_BASED"
       generated_at TIMESTAMP DEFAULT NOW(),
       expired_at TIMESTAMP,
       deleted_at TIMESTAMP
);

CREATE INDEX idx_recommendation_user_id ON recommender.recommendation_result(user_id);

-- Feedback của user
CREATE TABLE recommender.feedback (
      id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
      user_id UUID NOT NULL,
      recommendation_id UUID NOT NULL,
      is_helpful BOOLEAN,
      comment TEXT,
      created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_feedback_user_id ON recommender.feedback(user_id);

-- Theo dõi job sinh gợi ý
CREATE TABLE recommender.recommender_job (
     id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
     model_name VARCHAR(100),
     job_type VARCHAR(50),               -- RETRAIN, PREDICT, ...
     accuracy FLOAT,
     status VARCHAR(20) NOT NULL,
     message TEXT,
     started_at TIMESTAMP DEFAULT NOW(),
     finished_at TIMESTAMP
);