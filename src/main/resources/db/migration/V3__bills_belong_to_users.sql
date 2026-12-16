-- Bills had no owner before, so the old test data is removed.
-- (With real users you would assign the old bills to an owner instead of deleting them.)
DELETE FROM payments;
DELETE FROM bills;

ALTER TABLE bills ADD COLUMN user_id BIGINT NOT NULL REFERENCES users (id);

CREATE INDEX idx_bills_user_id ON bills (user_id);
