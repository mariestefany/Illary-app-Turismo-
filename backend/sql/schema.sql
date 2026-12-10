-- Esquema relacional de Illari (PostgreSQL)

CREATE TABLE IF NOT EXISTS usuarios (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    rol VARCHAR(20) NOT NULL DEFAULT 'usuario'
        CHECK (rol IN ('usuario', 'negocio', 'admin')),
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS categorias (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    tipo VARCHAR(30) NOT NULL
        CHECK (tipo IN ('atractivo', 'hospedaje', 'restaurante', 'transporte', 'servicio'))
);

CREATE TABLE IF NOT EXISTS lugares (
    id SERIAL PRIMARY KEY,
    tipo VARCHAR(30) NOT NULL
        CHECK (tipo IN ('atractivo', 'hospedaje', 'restaurante', 'transporte', 'servicio')),
    nombre VARCHAR(160) NOT NULL,
    descripcion TEXT NOT NULL,
    categoria_id INTEGER NOT NULL REFERENCES categorias(id) ON DELETE RESTRICT,
    lat DOUBLE PRECISION NOT NULL,
    lng DOUBLE PRECISION NOT NULL,
    direccion VARCHAR(240) NOT NULL,
    horario VARCHAR(120) NOT NULL DEFAULT '',
    contacto VARCHAR(120) NOT NULL DEFAULT '',
    imagen_url TEXT NOT NULL DEFAULT '',
    estado VARCHAR(20) NOT NULL DEFAULT 'pendiente'
        CHECK (estado IN ('pendiente', 'publicado', 'oculto')),
    dueno_id INTEGER REFERENCES usuarios(id) ON DELETE SET NULL,
    es_muestra BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS capitulos (
    id SERIAL PRIMARY KEY,
    lugar_id INTEGER NOT NULL REFERENCES lugares(id) ON DELETE CASCADE,
    orden INTEGER NOT NULL,
    titulo VARCHAR(160) NOT NULL,
    texto TEXT NOT NULL,
    imagen_url TEXT NOT NULL DEFAULT '',
    consejo_guia TEXT NOT NULL DEFAULT '',
    UNIQUE (lugar_id, orden)
);

CREATE TABLE IF NOT EXISTS itinerarios (
    id SERIAL PRIMARY KEY,
    usuario_id INTEGER NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    nombre VARCHAR(140) NOT NULL,
    fecha DATE NOT NULL,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS itinerario_lugares (
    itinerario_id INTEGER NOT NULL REFERENCES itinerarios(id) ON DELETE CASCADE,
    lugar_id INTEGER NOT NULL REFERENCES lugares(id) ON DELETE CASCADE,
    orden INTEGER NOT NULL,
    hora_sugerida VARCHAR(10) NOT NULL DEFAULT '09:00',
    PRIMARY KEY (itinerario_id, lugar_id)
);

CREATE TABLE IF NOT EXISTS favoritos (
    usuario_id INTEGER NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    lugar_id INTEGER NOT NULL REFERENCES lugares(id) ON DELETE CASCADE,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (usuario_id, lugar_id)
);

CREATE TABLE IF NOT EXISTS resenas (
    id SERIAL PRIMARY KEY,
    usuario_id INTEGER NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    lugar_id INTEGER NOT NULL REFERENCES lugares(id) ON DELETE CASCADE,
    puntaje INTEGER NOT NULL CHECK (puntaje BETWEEN 1 AND 5),
    comentario TEXT NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'publicado'
        CHECK (estado IN ('publicado', 'oculto')),
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (usuario_id, lugar_id)
);

-- Extensión opcional (solo si alcanza el tiempo; sin pagos)
CREATE TABLE IF NOT EXISTS reservas (
    id SERIAL PRIMARY KEY,
    usuario_id INTEGER NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    lugar_id INTEGER NOT NULL REFERENCES lugares(id) ON DELETE CASCADE,
    llegada DATE NOT NULL,
    salida DATE NOT NULL,
    personas INTEGER NOT NULL CHECK (personas >= 1),
    nota TEXT NOT NULL DEFAULT '',
    estado VARCHAR(20) NOT NULL DEFAULT 'pendiente'
        CHECK (estado IN ('pendiente', 'confirmada', 'rechazada')),
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
