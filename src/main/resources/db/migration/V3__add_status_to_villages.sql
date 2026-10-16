
ALTER TABLE villages
ADD COLUMN status VARCHAR(30) NOT NULL DEFAULT 'DRAFT';

ALTER TABLE villages
ADD CONSTRAINT chk_villages_status
CHECK (status IN ('DRAFT', 'PENDING_REVIEW', 'APPROVED', 'REJECTED'));

CREATE INDEX idx_villages_status ON villages (status);
