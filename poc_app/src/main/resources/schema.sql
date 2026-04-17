-- =============================================================
-- YOUR CAR YOUR WAY - Script initialisation base de donnees
-- Base : PostgreSQL 15 (compatible MySQL 8 avec ajustements mineurs)
-- Norme : 3NF (Troisieme Forme Normale)
-- =============================================================

-- ---------------------------------------------------------------
-- TABLE : users
-- Gestion des comptes clients
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,  -- bcrypt hash
    first_name  VARCHAR(100) NOT NULL,
    last_name   VARCHAR(100) NOT NULL,
    birth_date  DATE,
    address     TEXT,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    deleted_at  TIMESTAMP           -- soft delete (RGPD)
);

-- ---------------------------------------------------------------
-- TABLE : agencies
-- Agences de location (ville + coordonnees)
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS agencies (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name        VARCHAR(200) NOT NULL,
    city        VARCHAR(100) NOT NULL,
    country     VARCHAR(100) NOT NULL,
    address     TEXT,
    phone       VARCHAR(30),
    created_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ---------------------------------------------------------------
-- TABLE : vehicles
-- Catalogue des vehicules disponibles (norme ACRISS)
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS vehicles (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    acriss_code     CHAR(4) NOT NULL,   -- norme ACRISS (ex: CCAR)
    brand           VARCHAR(100) NOT NULL,
    model           VARCHAR(100) NOT NULL,
    agency_id       UUID NOT NULL REFERENCES agencies(id),
    daily_rate      NUMERIC(10,2) NOT NULL,
    available       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ---------------------------------------------------------------
-- TABLE : reservations
-- Gestion des reservations de location
-- Regles metier :
--   - modification possible jusqu'a 48h avant le debut
--   - remboursement 25% si annulation a moins d'une semaine
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS reservations (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id             UUID NOT NULL REFERENCES users(id),
    vehicle_id          UUID NOT NULL REFERENCES vehicles(id),
    pickup_agency_id    UUID NOT NULL REFERENCES agencies(id),
    return_agency_id    UUID NOT NULL REFERENCES agencies(id),
    start_datetime      TIMESTAMP NOT NULL,
    end_datetime        TIMESTAMP NOT NULL,
    total_amount        NUMERIC(10,2) NOT NULL,
    status              VARCHAR(30) NOT NULL DEFAULT 'PENDING',
                        -- PENDING | CONFIRMED | MODIFIED | CANCELLED
    stripe_payment_id   VARCHAR(255),  -- reference Stripe
    created_at          TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_dates CHECK (end_datetime > start_datetime)
);

-- ---------------------------------------------------------------
-- TABLE : chat_sessions
-- Sessions de chat entre un client et le support
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS chat_sessions (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID REFERENCES users(id),  -- null si utilisateur non connecte
    status      VARCHAR(20) NOT NULL DEFAULT 'OPEN', -- OPEN | CLOSED
    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    closed_at   TIMESTAMP
);

-- ---------------------------------------------------------------
-- TABLE : chat_messages
-- Messages echanges dans une session de chat
-- Couverture critere guide mentor : PoC chat fonctionnel
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS chat_messages (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id  UUID NOT NULL REFERENCES chat_sessions(id),
    author_name VARCHAR(100) NOT NULL,
    type        VARCHAR(10) NOT NULL,  -- CLIENT | SUPPORT | SYSTEM
    content     TEXT NOT NULL,
    sent_at     TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ---------------------------------------------------------------
-- INDEX pour les performances
-- ---------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_reservations_user    ON reservations(user_id);
CREATE INDEX IF NOT EXISTS idx_reservations_vehicle ON reservations(vehicle_id);
CREATE INDEX IF NOT EXISTS idx_chat_messages_session ON chat_messages(session_id);
CREATE INDEX IF NOT EXISTS idx_vehicles_agency      ON vehicles(agency_id);

-- ---------------------------------------------------------------
-- DONNEES DE TEST (pour la demo PoC)
-- ---------------------------------------------------------------
INSERT INTO agencies (id, name, city, country, address, phone) VALUES
  ('a1000000-0000-0000-0000-000000000001', 'Agence Paris Centre', 'Paris', 'FR', '10 rue de Rivoli, 75001 Paris', '+33 1 40 00 00 01'),
  ('a1000000-0000-0000-0000-000000000002', 'Agence Lyon Part-Dieu', 'Lyon', 'FR', '5 place Charles de Gaulle, 69003 Lyon', '+33 4 72 00 00 02'),
  ('a1000000-0000-0000-0000-000000000003', 'Agence Marseille Airport', 'Marseille', 'FR', 'Aeroport MP2, 13727 Marignane', '+33 4 91 00 00 03')
ON CONFLICT (id) DO NOTHING;

INSERT INTO vehicles (id, acriss_code, brand, model, agency_id, daily_rate, available) VALUES
  ('b2000000-0000-0000-0000-000000000001', 'CCAR', 'Peugeot', '308', 'a1000000-0000-0000-0000-000000000001', 45.00, true),
  ('b2000000-0000-0000-0000-000000000002', 'IFAR', 'Renault', 'Kangoo', 'a1000000-0000-0000-0000-000000000002', 65.00, true),
  ('b2000000-0000-0000-0000-000000000003', 'LDAR', 'Tesla', 'Model 3', 'a1000000-0000-0000-0000-000000000003', 120.00, true)
ON CONFLICT (id) DO NOTHING;
