-- The daily lesson now decides how many new words a user meets each day, so a
-- separate "new words per day" goal no longer means anything. Only the review
-- goal stays. No user has a goal row yet, so no data is lost.
ALTER TABLE daily_goals DROP CONSTRAINT ck_daily_goals_positive;
ALTER TABLE daily_goals DROP COLUMN daily_new_words_goal;
ALTER TABLE daily_goals
    ADD CONSTRAINT ck_daily_goals_reviews CHECK (daily_reviews_goal BETWEEN 5 AND 200);
