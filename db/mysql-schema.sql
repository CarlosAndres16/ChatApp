-- Esquema provisto por el usuario
CREATE DATABASE IF NOT EXISTS chatapp DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE chatapp;

CREATE TABLE IF NOT EXISTS usuarios (
  id           BIGINT PRIMARY KEY AUTO_INCREMENT,
  username     VARCHAR(50) NOT NULL UNIQUE,
  password     VARCHAR(255) NOT NULL,
  ipv4         VARCHAR(45),
  estado       ENUM('ACTIVO','INACTIVO') DEFAULT 'INACTIVO',
  creado_en    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS contactos (
  id        BIGINT PRIMARY KEY AUTO_INCREMENT,
  owner_id  BIGINT NOT NULL,
  contacto_id BIGINT NOT NULL,
  UNIQUE KEY uq_owner_contacto (owner_id, contacto_id),
  FOREIGN KEY (owner_id) REFERENCES usuarios(id) ON DELETE CASCADE,
  FOREIGN KEY (contacto_id) REFERENCES usuarios(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS grupos (
  id        BIGINT PRIMARY KEY AUTO_INCREMENT,
  nombre    VARCHAR(60) NOT NULL UNIQUE,
  creado_por BIGINT NOT NULL,
  FOREIGN KEY (creado_por) REFERENCES usuarios(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS grupo_miembros (
  id        BIGINT PRIMARY KEY AUTO_INCREMENT,
  grupo_id  BIGINT NOT NULL,
  usuario_id BIGINT NOT NULL,
  UNIQUE KEY uq_grupo_usuario (grupo_id, usuario_id),
  FOREIGN KEY (grupo_id) REFERENCES grupos(id) ON DELETE CASCADE,
  FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS mensajes (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  de_usuario  BIGINT NOT NULL,
  para_usuario BIGINT NULL,
  para_grupo  BIGINT NULL,
  texto       TEXT NOT NULL,
  ts_creado   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  entregado   BOOLEAN NOT NULL DEFAULT FALSE,
  FOREIGN KEY (de_usuario) REFERENCES usuarios(id),
  FOREIGN KEY (para_usuario) REFERENCES usuarios(id),
  FOREIGN KEY (para_grupo) REFERENCES grupos(id),
  CHECK ((para_usuario IS NOT NULL) XOR (para_grupo IS NOT NULL))
);

CREATE INDEX IF NOT EXISTS ix_mensajes_pend_u ON mensajes (para_usuario, entregado);
CREATE INDEX IF NOT EXISTS ix_mensajes_pend_g ON mensajes (para_grupo, entregado);

