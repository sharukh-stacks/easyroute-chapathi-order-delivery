-- The JPA model represents ISO weekdays as Java int, so keep the SQL type aligned.
-- This is a follow-up migration because V1 may already have been applied locally.
ALTER TABLE business_non_delivery_weekdays
    ALTER COLUMN iso_day_of_week TYPE INTEGER;
