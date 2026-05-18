-- Clean up existing tables to ensure a fresh, repeatable execution
DROP TABLE IF EXISTS refresh_tokens CASCADE;
DROP TABLE IF EXISTS user_roles CASCADE;
DROP TABLE IF EXISTS role_permissions CASCADE;
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS roles CASCADE;
DROP TABLE IF EXISTS permissions CASCADE;

-- Create Permissions Table
CREATE TABLE permissions (
    id UUID PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

-- Create Roles Table
CREATE TABLE roles (
    id UUID PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

-- Create Role-Permissions Junction Table
CREATE TABLE role_permissions (
    role_id UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    permission_id UUID NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

-- Create Users Table
CREATE TABLE users (
    id UUID PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

-- Create User-Roles Junction Table
CREATE TABLE user_roles (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

-- Create Refresh Tokens Table
CREATE TABLE refresh_tokens (
    id UUID PRIMARY KEY,
    token VARCHAR(500) UNIQUE NOT NULL,
    expiry_date TIMESTAMP WITH TIME ZONE NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

-- Indexing Strategy: Create optimized indexes for active entries
CREATE INDEX idx_users_email ON users(email) WHERE is_deleted = FALSE;
CREATE INDEX idx_refresh_tokens_token ON refresh_tokens(token) WHERE is_deleted = FALSE;
CREATE INDEX idx_permissions_name ON permissions(name) WHERE is_deleted = FALSE;
CREATE INDEX idx_roles_name ON roles(name) WHERE is_deleted = FALSE;

-- =========================================================================
-- SYSTEM DATA SEEDING (Idempotent seed data for core system functionality)
-- =========================================================================

-- Seed Core Permissions
INSERT INTO permissions (id, name, created_by, updated_by) VALUES
('1a1a1a1a-1a1a-1a1a-1a1a-1a1a1a1a1a1a', 'READ_PRIVILEGE', 'system', 'system'),
('2b2b2b2b-2b2b-2b2b-2b2b-2b2b2b2b2b2b', 'WRITE_PRIVILEGE', 'system', 'system'),
('3c3c3c3c-3c3c-3c3c-3c3c-3c3c3c3c3c3c', 'DELETE_PRIVILEGE', 'system', 'system'),
('4d4d4d4d-4d4d-4d4d-4d4d-4d4d4d4d4d4d', 'MANAGE_USERS', 'system', 'system');

-- Seed Core Roles
INSERT INTO roles (id, name, created_by, updated_by) VALUES
('aa1a1a1a-1a1a-1a1a-1a1a-1a1a1a1a1a1a', 'ROLE_ADMIN', 'system', 'system'),
('bb2b2b2b-2b2b-2b2b-2b2b-2b2b2b2b2b2b', 'ROLE_MANUFACTURER', 'system', 'system'),
('cc3c3c3c-3c3c-3c3c-3c3c-3c3c3c3c3c3c', 'ROLE_RETAILER', 'system', 'system'),
('dd4d4d4d-4d4d-4d4d-4d4d-4d4d4d4d4d4d', 'ROLE_USER', 'system', 'system');

-- Map Permissions to Core Roles
-- ROLE_ADMIN: Gets all permissions
INSERT INTO role_permissions (role_id, permission_id) VALUES
('aa1a1a1a-1a1a-1a1a-1a1a-1a1a1a1a1a1a', '1a1a1a1a-1a1a-1a1a-1a1a-1a1a1a1a1a1a'),
('aa1a1a1a-1a1a-1a1a-1a1a-1a1a1a1a1a1a', '2b2b2b2b-2b2b-2b2b-2b2b-2b2b2b2b2b2b'),
('aa1a1a1a-1a1a-1a1a-1a1a-1a1a1a1a1a1a', '3c3c3c3c-3c3c-3c3c-3c3c-3c3c3c3c3c3c'),
('aa1a1a1a-1a1a-1a1a-1a1a-1a1a1a1a1a1a', '4d4d4d4d-4d4d-4d4d-4d4d-4d4d4d4d4d4d');

-- ROLE_MANUFACTURER: Gets Read, Write permissions
INSERT INTO role_permissions (role_id, permission_id) VALUES
('bb2b2b2b-2b2b-2b2b-2b2b-2b2b2b2b2b2b', '1a1a1a1a-1a1a-1a1a-1a1a-1a1a1a1a1a1a'),
('bb2b2b2b-2b2b-2b2b-2b2b-2b2b2b2b2b2b', '2b2b2b2b-2b2b-2b2b-2b2b-2b2b2b2b2b2b');

-- ROLE_RETAILER: Gets Read, Write permissions
INSERT INTO role_permissions (role_id, permission_id) VALUES
('cc3c3c3c-3c3c-3c3c-3c3c-3c3c3c3c3c3c', '1a1a1a1a-1a1a-1a1a-1a1a-1a1a1a1a1a1a'),
('cc3c3c3c-3c3c-3c3c-3c3c-3c3c3c3c3c3c', '2b2b2b2b-2b2b-2b2b-2b2b-2b2b2b2b2b2b');

-- ROLE_USER: Gets Read permission only
INSERT INTO role_permissions (role_id, permission_id) VALUES
('dd4d4d4d-4d4d-4d4d-4d4d-4d4d4d4d4d4d', '1a1a1a1a-1a1a-1a1a-1a1a-1a1a1a1a1a1a');