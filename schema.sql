-- Activer l'extension PostGIS pour les types géographiques
CREATE EXTENSION IF NOT EXISTS postgis;

-- 1. Table citoyen
CREATE TABLE IF NOT EXISTS citoyen (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nom VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    telephone VARCHAR(20) NOT NULL,
    localisation geometry(Point, 4326) NOT NULL,
    photo_profil VARCHAR(500),
    last_login TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 2. Table contact_urgence
CREATE TABLE IF NOT EXISTS contact_urgence (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nom VARCHAR(100) NOT NULL,
    telephone VARCHAR(20) NOT NULL,
    relation VARCHAR(20) NOT NULL,
    citoyen_id UUID REFERENCES citoyen(id) ON DELETE CASCADE
);

-- 3. Table alerte
CREATE TABLE IF NOT EXISTS alerte (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    type VARCHAR(30) NOT NULL,
    description TEXT NOT NULL,
    photo_preuve VARCHAR(500),
    localisation geometry(Point, 4326) NOT NULL,
    statut VARCHAR(20) NOT NULL,
    citoyen_id UUID REFERENCES citoyen(id) ON DELETE CASCADE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 4. Table indice
CREATE TABLE IF NOT EXISTS indice (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    texte TEXT NOT NULL,
    photo_preuve VARCHAR(500),
    localisation geometry(Point, 4326) NOT NULL,
    citoyen_id UUID REFERENCES citoyen(id) ON DELETE CASCADE,
    alerte_id UUID REFERENCES alerte(id) ON DELETE CASCADE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 5. Table autorite
CREATE TABLE IF NOT EXISTS autorite (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nom VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    password VARCHAR(150) NOT NULL,
    telephone VARCHAR(20) NOT NULL,
    role VARCHAR(20) NOT NULL,
    zone geometry(Polygon, 4326) NOT NULL,
    actif BOOLEAN NOT NULL
);

-- 6. Table annonce
CREATE TABLE IF NOT EXISTS annonce (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    titre VARCHAR(200) NOT NULL,
    contenu TEXT NOT NULL,
    zone geometry(Polygon, 4326) NOT NULL,
    autorite_id UUID REFERENCES autorite(id) ON DELETE CASCADE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);
