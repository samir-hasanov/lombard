-- Initial Data Setup for Lombard System
-- This script creates initial roles, permissions, and admin user

-- Insert permissions
INSERT INTO permissions (name, description) VALUES
('READ_CUSTOMERS', 'Müştəriləri oxumaq icazəsi'),
('WRITE_CUSTOMERS', 'Müştəri yaratmaq və redaktə etmək icazəsi'),
('DELETE_CUSTOMERS', 'Müştəri silmək icazəsi'),
('READ_CREDITS', 'Kreditləri oxumaq icazəsi'),
('WRITE_CREDITS', 'Kredit yaratmaq və redaktə etmək icazəsi'),
('DELETE_CREDITS', 'Kredit silmək icazəsi'),
('READ_PLEDGES', 'Girovları oxumaq icazəsi'),
('WRITE_PLEDGES', 'Girov yaratmaq və redaktə etmək icazəsi'),
('DELETE_PLEDGES', 'Girov silmək icazəsi'),
('READ_USERS', 'İstifadəçiləri oxumaq icazəsi'),
('WRITE_USERS', 'İstifadəçi yaratmaq və redaktə etmək icazəsi'),
('DELETE_USERS', 'İstifadəçi silmək icazəsi'),
('MANAGE_ROLES', 'Rolları idarə etmək icazəsi'),
('VIEW_STATISTICS', 'Statistikaları görmək icazəsi'),
('GENERATE_REPORTS', 'Hesabatlar yaratmaq icazəsi')
ON CONFLICT (name) DO NOTHING;

-- Insert roles
INSERT INTO lombard_roles (name, created_at) VALUES
('ADMIN', NOW()),
('MANAGER', NOW()),
('OPERATOR', NOW()),
('VIEWER', NOW())
ON CONFLICT (name) DO NOTHING;

-- Assign permissions to roles
-- Admin role gets all permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM lombard_roles r, permissions p
WHERE r.name = 'ADMIN'
ON CONFLICT DO NOTHING;

-- Manager role gets most permissions except user management
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM lombard_roles r, permissions p
WHERE r.name = 'MANAGER' 
AND p.name NOT IN ('WRITE_USERS', 'DELETE_USERS', 'MANAGE_ROLES')
ON CONFLICT DO NOTHING;

-- Operator role gets basic CRUD permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM lombard_roles r, permissions p
WHERE r.name = 'OPERATOR' 
AND p.name IN ('READ_CUSTOMERS', 'WRITE_CUSTOMERS', 'READ_CREDITS', 'WRITE_CREDITS', 'READ_PLEDGES', 'WRITE_PLEDGES')
ON CONFLICT DO NOTHING;

-- Viewer role gets only read permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM lombard_roles r, permissions p
WHERE r.name = 'VIEWER' 
AND p.name LIKE 'READ_%'
ON CONFLICT DO NOTHING;

-- Create admin user (password: admin123)
INSERT INTO lombard_users (username, email, password, active, phone_number, created_at)
VALUES ('admin', 'admin@lombard.az', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', true, '+994501234567', NOW())
ON CONFLICT (username) DO NOTHING;

-- Assign admin role to admin user
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM lombard_users u, lombard_roles r
WHERE u.username = 'admin' AND r.name = 'ADMIN'
ON CONFLICT DO NOTHING;

-- Insert sample branches
INSERT INTO customers (first_name, last_name, father_name, id_number, id_issue_date, id_issuing_authority, registered_address, actual_address, branch_name, application_date, is_deleted)
VALUES 
('Bakı', 'Şəhər', 'Sahil', 'BAK001', '2020-01-01', 'DİA', 'Bakı şəhəri', 'Sahil qəsəbəsi', 'Bakı ş., Sahil qəs.', NOW(), false),
('Gəncə', 'Şəhər', 'Mərkəz', 'GAN002', '2020-01-01', 'DİA', 'Gəncə şəhəri', 'Mərkəz rayonu', 'Gəncə ş., Mərkəz r.', NOW(), false),
('Sumqayıt', 'Şəhər', '28 May', 'SUM003', '2020-01-01', 'DİA', 'Sumqayıt şəhəri', '28 May küçəsi', 'Sumqayıt ş., 28 May k.', NOW(), false)
ON CONFLICT (id_number) DO NOTHING; 