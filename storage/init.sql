CREATE TABLE IF NOT EXISTS match_results (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    request_hash VARCHAR(64) UNIQUE NOT NULL,
    resume_text TEXT NOT NULL,
    jd_text TEXT NOT NULL,
    score NUMERIC(5,2) NOT NULL,
    matched_skills TEXT[] NOT NULL,
    missing_skills TEXT[] NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_request_hash ON match_results(request_hash);
