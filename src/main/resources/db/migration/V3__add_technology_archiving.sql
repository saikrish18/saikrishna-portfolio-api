-- Technologies are referenced by projects/engineering_focus/ai_experience via ON DELETE CASCADE
-- join tables, so hard-deleting one would silently wipe those associations. Soft-delete instead
-- (per plan §23), consistent with how projects/experience/skills use a status column.
ALTER TABLE technologies ADD COLUMN archived BOOLEAN NOT NULL DEFAULT false;
CREATE INDEX idx_technologies_archived ON technologies(archived);
