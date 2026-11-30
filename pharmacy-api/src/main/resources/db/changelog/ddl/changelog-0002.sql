--liquibase formatted sql

--changeset collins:add-type-varchar-column
ALTER TABLE medicine ADD COLUMN type_varchar VARCHAR(255);

--changeset collins:migrate-type-values
UPDATE medicine
SET type_varchar =
        CASE type
            WHEN 0 THEN 'TABLET'
            WHEN 1 THEN 'CAPSULE'
            WHEN 2 THEN 'SYRUP'
            ELSE 'UNKNOWN'
            END;

--changeset collins:replace-type-column
ALTER TABLE medicine DROP COLUMN type;

ALTER TABLE medicine RENAME COLUMN type_varchar TO type;