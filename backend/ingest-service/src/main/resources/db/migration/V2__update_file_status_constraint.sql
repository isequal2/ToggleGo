-- Drop old constraint
ALTER TABLE ingested_files DROP CONSTRAINT IF EXISTS ingested_files_status_check;

-- Update existing COMPLETED records to TRANSFORMED
UPDATE ingested_files SET status = 'TRANSFORMED' WHERE status = 'COMPLETED';

-- Add new constraint
ALTER TABLE ingested_files ADD CONSTRAINT ingested_files_status_check 
CHECK (status IN ('UPLOADED', 'PROCESSING', 'TRANSFORMED', 'FAILED'));

