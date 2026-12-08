-- Use email as customer name, blank names not allowed anymore
UPDATE customers
SET name = email
WHERE trim(name) = '';

UPDATE customers
SET name = trim(name)
WHERE trim(name) <> name;

ALTER TABLE customers
ADD CONSTRAINT customers_name_not_blank CHECK (trim(name) <> ''),
ADD CONSTRAINT customers_name_trimmed CHECK (trim(name) = name);