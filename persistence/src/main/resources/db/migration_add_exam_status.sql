-- Migration script to add status column to exams table
-- This script is idempotent and can be run multiple times safely

-- Add status column if it doesn't exist
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'exams' AND column_name = 'status'
    ) THEN
        ALTER TABLE exams ADD COLUMN status varchar(20) NOT NULL DEFAULT 'PENDING_PATIENT';
        
        -- Update existing exams based on current state
        -- If no result files exist -> PENDING_PATIENT
        -- If result files exist but no observations -> PENDING_DOCTOR
        -- If result files exist and observations exist -> COMPLETED
        
        UPDATE exams e
        SET status = CASE
            WHEN NOT EXISTS (
                SELECT 1 FROM folder_files ff 
                WHERE ff.folder_id = e.result_folder_id
            ) THEN 'PENDING_PATIENT'
            WHEN EXISTS (
                SELECT 1 FROM folder_files ff 
                WHERE ff.folder_id = e.result_folder_id
            ) AND (e.result_response IS NULL OR e.result_response = '') THEN 'PENDING_DOCTOR'
            WHEN EXISTS (
                SELECT 1 FROM folder_files ff 
                WHERE ff.folder_id = e.result_folder_id
            ) AND e.result_response IS NOT NULL AND e.result_response != '' THEN 'COMPLETED'
            ELSE 'PENDING_PATIENT'
        END;
        
        RAISE NOTICE 'Status column added to exams table and existing data migrated';
    ELSE
        RAISE NOTICE 'Status column already exists in exams table';
    END IF;
END $$;
