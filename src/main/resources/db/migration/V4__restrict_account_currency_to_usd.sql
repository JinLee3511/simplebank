ALTER TABLE accounts
DROP CONSTRAINT accounts_currency_format,
ADD CONSTRAINT accounts_currency_usd_only CHECK (currency = 'USD');