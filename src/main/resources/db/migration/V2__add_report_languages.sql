ALTER TABLE users
    ADD COLUMN IF NOT EXISTS preferred_language VARCHAR(20);

UPDATE users
SET preferred_language = 'FRENCH'
WHERE preferred_language IS NULL;

ALTER TABLE users
    ALTER COLUMN preferred_language SET DEFAULT 'FRENCH',
    ALTER COLUMN preferred_language SET NOT NULL;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'ck_users_preferred_language'
          AND conrelid = 'users'::regclass
    ) THEN
        ALTER TABLE users
            ADD CONSTRAINT ck_users_preferred_language
                CHECK (preferred_language IN ('FRENCH', 'ARABIC'));
    END IF;
END $$;

ALTER TABLE reports
    ADD COLUMN IF NOT EXISTS language VARCHAR(20);

UPDATE reports
SET language = 'FRENCH'
WHERE language IS NULL;

ALTER TABLE reports
    ALTER COLUMN language SET NOT NULL;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'ck_reports_language'
          AND conrelid = 'reports'::regclass
    ) THEN
        ALTER TABLE reports
            ADD CONSTRAINT ck_reports_language
                CHECK (language IN ('FRENCH', 'ARABIC'));
    END IF;
END $$;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM reports
        GROUP BY application_id, language
        HAVING COUNT(*) > 1
    ) THEN
        RAISE EXCEPTION
            'Cannot add uk_reports_application_language: duplicate application/language rows exist';
    END IF;
END $$;

DO $$
DECLARE
    constraint_name TEXT;
BEGIN
    FOR constraint_name IN
        SELECT constraint_info.constraint_name
        FROM information_schema.table_constraints constraint_info
        JOIN information_schema.constraint_column_usage column_info
          ON column_info.constraint_schema = constraint_info.constraint_schema
         AND column_info.constraint_name = constraint_info.constraint_name
        WHERE constraint_info.table_schema = current_schema()
          AND constraint_info.table_name = 'reports'
          AND constraint_info.constraint_type = 'UNIQUE'
        GROUP BY constraint_info.constraint_name
        HAVING array_agg(column_info.column_name::TEXT ORDER BY column_info.column_name::TEXT)
            = ARRAY['application_id']::TEXT[]
    LOOP
        EXECUTE format('ALTER TABLE reports DROP CONSTRAINT %I', constraint_name);
    END LOOP;
END $$;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'uk_reports_application_language'
          AND conrelid = 'reports'::regclass
    ) THEN
        ALTER TABLE reports
            ADD CONSTRAINT uk_reports_application_language
                UNIQUE (application_id, language);
    END IF;
END $$;
