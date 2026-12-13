ALTER TABLE clients
    ALTER COLUMN phone DROP NOT NULL;

ALTER TABLE clients
    ADD CONSTRAINT chk_clients_contact
        CHECK (email IS NOT NULL OR phone IS NOT NULL);

ALTER TABLE companies
    ADD CONSTRAINT uq_companies_company_email UNIQUE (company_email);
