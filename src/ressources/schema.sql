CREATE TABLE IF NOT EXISTS tontines (
    id BIGSERIAL PRIMARY KEY,
    nom VARCHAR(60) NOT NULL,
    montant BIGINT NOT NULL CHECK (montant > 0),
    periodicite VARCHAR(20) NOT NULL,
    max_membres INT NOT NULL,
    date_debut DATE NOT NULL
);

CREATE TABLE IF NOT EXISTS membres (
    id BIGSERIAL PRIMARY KEY,
    tontine_id BIGINT NOT NULL REFERENCES tontines (id),
    nom VARCHAR(60) NOT NULL,
    telephone CHAR(8) NOT NULL CHECK (telephone ~ '^[0-9]{8}$'),
    role VARCHAR(20) NOT NULL,
    actif BOOLEAN NOT NULL,
    canal VARCHAR(20) NOT NULL,
    email VARCHAR(120) NOT NULL,
    UNIQUE (tontine_id, telephone)
);

ALTER TABLE membres ADD COLUMN IF NOT EXISTS sexe VARCHAR(10) NOT NULL DEFAULT 'FEMME';

CREATE TABLE IF NOT EXISTS comptes (
    telephone CHAR(8) PRIMARY KEY,
    empreinte_pin VARCHAR(200) NOT NULL,
    echecs INT NOT NULL,
    bloque_jusqua TIMESTAMP
);

CREATE TABLE IF NOT EXISTS operations (
    id BIGSERIAL PRIMARY KEY,
    tontine_id BIGINT NOT NULL REFERENCES tontines (id),
    membre_id BIGINT NOT NULL REFERENCES membres (id),
    periode INT NOT NULL,
    type VARCHAR(30) NOT NULL,
    montant BIGINT NOT NULL,
    date_operation TIMESTAMP NOT NULL,
    auteur_id BIGINT NOT NULL REFERENCES membres (id),
    origine_id BIGINT REFERENCES operations (id),
    motif VARCHAR(200) NOT NULL,
    reference VARCHAR(50)
);

CREATE UNIQUE INDEX IF NOT EXISTS une_seule_correction
    ON operations (origine_id) WHERE type = 'CORRECTION';

CREATE TABLE IF NOT EXISTS traces_ordre (
    id BIGSERIAL PRIMARY KEY,
    tontine_id BIGINT NOT NULL REFERENCES tontines (id),
    auteur_id BIGINT NOT NULL REFERENCES membres (id),
    date_trace TIMESTAMP NOT NULL,
    description VARCHAR(8000) NOT NULL
);

CREATE TABLE IF NOT EXISTS tours (
    tontine_id BIGINT NOT NULL REFERENCES tontines (id),
    periode INT NOT NULL,
    beneficiaire_id BIGINT NOT NULL REFERENCES membres (id),
    PRIMARY KEY (tontine_id, periode),
    UNIQUE (tontine_id, beneficiaire_id)
);

CREATE TABLE IF NOT EXISTS messages (
    id BIGSERIAL PRIMARY KEY,
    cle VARCHAR(100) NOT NULL UNIQUE,
    membre_id BIGINT NOT NULL REFERENCES membres (id),
    type VARCHAR(20) NOT NULL,
    texte VARCHAR(160) NOT NULL,
    statut VARCHAR(20) NOT NULL,
    tentatives INT NOT NULL,
    canal_utilise VARCHAR(20) NOT NULL,
    cree_le TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS recus (
    id BIGSERIAL PRIMARY KEY,
    operation_id BIGINT NOT NULL UNIQUE REFERENCES operations (id),
    tontine_id BIGINT NOT NULL REFERENCES tontines (id),
    membre_id BIGINT NOT NULL REFERENCES membres (id),
    nature VARCHAR(30) NOT NULL,
    montant BIGINT NOT NULL,
    penalite_due BIGINT NOT NULL,
    membre VARCHAR(60) NOT NULL,
    telephone_masque VARCHAR(20) NOT NULL,
    tontine VARCHAR(60) NOT NULL,
    periode INT NOT NULL,
    periodes INT NOT NULL,
    mode VARCHAR(30) NOT NULL,
    reference VARCHAR(50) NOT NULL,
    date_paiement TIMESTAMP NOT NULL,
    date_emission TIMESTAMP NOT NULL,
    code VARCHAR(20) NOT NULL UNIQUE,
    jeton VARCHAR(40) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS verifications_recus (
    id BIGSERIAL PRIMARY KEY,
    tontine_id BIGINT NOT NULL REFERENCES tontines (id),
    acteur_id BIGINT NOT NULL REFERENCES membres (id),
    recu_id BIGINT REFERENCES recus (id),
    resultat VARCHAR(20) NOT NULL,
    date_verification TIMESTAMP NOT NULL
);

CREATE OR REPLACE FUNCTION interdire_modification() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'RG10 : une operation financiere ne se modifie pas';
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE TRIGGER operations_en_ajout_seul
    BEFORE UPDATE OR DELETE ON operations
    FOR EACH ROW EXECUTE FUNCTION interdire_modification();

CREATE OR REPLACE TRIGGER traces_en_ajout_seul
    BEFORE UPDATE OR DELETE ON traces_ordre
    FOR EACH ROW EXECUTE FUNCTION interdire_modification();

CREATE OR REPLACE TRIGGER recus_en_ajout_seul
    BEFORE UPDATE OR DELETE ON recus
    FOR EACH ROW EXECUTE FUNCTION interdire_modification();

CREATE OR REPLACE TRIGGER verifications_en_ajout_seul
    BEFORE UPDATE OR DELETE ON verifications_recus
    FOR EACH ROW EXECUTE FUNCTION interdire_modification();
