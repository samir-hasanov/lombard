-- Database Indexes for Performance Optimization
-- This script creates all necessary indexes for optimal performance

-- User table indexes
CREATE INDEX IF NOT EXISTS idx_users_username ON lombard_users(username);
CREATE INDEX IF NOT EXISTS idx_users_email ON lombard_users(email);
CREATE INDEX IF NOT EXISTS idx_users_active_created ON lombard_users(active, created_at);
CREATE INDEX IF NOT EXISTS idx_users_phone ON lombard_users(phone_number);

-- Customer table indexes
CREATE INDEX IF NOT EXISTS idx_customers_id_number ON customers(id_number);
CREATE INDEX IF NOT EXISTS idx_customers_deleted ON customers(is_deleted);
CREATE INDEX IF NOT EXISTS idx_customers_application_date ON customers(application_date);
CREATE INDEX IF NOT EXISTS idx_customers_branch ON customers(branch_name);
CREATE INDEX IF NOT EXISTS idx_customers_deleted_app_date ON customers(is_deleted, application_date);

-- Credit table indexes
CREATE INDEX IF NOT EXISTS idx_credits_pledge_number ON credits(pledge_number);
CREATE INDEX IF NOT EXISTS idx_credits_customer_id ON credits(customer_id);
CREATE INDEX IF NOT EXISTS idx_credits_deleted ON credits(is_deleted);
CREATE INDEX IF NOT EXISTS idx_credits_application_date ON credits(application_date);
CREATE INDEX IF NOT EXISTS idx_credits_year ON credits(year);
CREATE INDEX IF NOT EXISTS idx_credits_deleted_customer ON credits(is_deleted, customer_id);
CREATE INDEX IF NOT EXISTS idx_credits_deleted_date ON credits(is_deleted, application_date);
CREATE INDEX IF NOT EXISTS idx_credits_amount_range ON credits(amount) WHERE is_deleted = false;

-- Pledge table indexes
CREATE INDEX IF NOT EXISTS idx_pledges_credit_id ON pledges(credit_id);
CREATE INDEX IF NOT EXISTS idx_pledges_deleted ON pledges(is_deleted);
CREATE INDEX IF NOT EXISTS idx_pledges_value ON pledges(value) WHERE is_deleted = false;
CREATE INDEX IF NOT EXISTS idx_pledges_purity ON pledges(purity);

-- Token table indexes
CREATE INDEX IF NOT EXISTS idx_tokens_token ON tokens(token);
CREATE INDEX IF NOT EXISTS idx_tokens_user_id ON tokens(user_id);
CREATE INDEX IF NOT EXISTS idx_tokens_valid ON tokens(user_id, expired, revoked);
CREATE INDEX IF NOT EXISTS idx_tokens_created_at ON tokens(created_at);

-- Role and Permission indexes
CREATE INDEX IF NOT EXISTS idx_roles_name ON lombard_roles(name);
CREATE INDEX IF NOT EXISTS idx_permissions_name ON permissions(name);

-- Junction table indexes
CREATE INDEX IF NOT EXISTS idx_user_roles_user_id ON user_roles(user_id);
CREATE INDEX IF NOT EXISTS idx_user_roles_role_id ON user_roles(role_id);
CREATE INDEX IF NOT EXISTS idx_role_permissions_role_id ON role_permissions(role_id);
CREATE INDEX IF NOT EXISTS idx_role_permissions_permission_id ON role_permissions(permission_id);

-- Customer phones collection table index
CREATE INDEX IF NOT EXISTS idx_customer_phones_customer_id ON customer_phones(customer_id);

-- Pledge items collection table index
CREATE INDEX IF NOT EXISTS idx_pledge_items_pledge_id ON pledge_items(pledge_id);

-- Partial indexes for better performance
CREATE INDEX IF NOT EXISTS idx_credits_active_amount ON credits(amount) WHERE is_deleted = false;
CREATE INDEX IF NOT EXISTS idx_customers_active_branch ON customers(branch_name) WHERE is_deleted = false;
CREATE INDEX IF NOT EXISTS idx_pledges_active_value ON pledges(value) WHERE is_deleted = false;

-- Composite indexes for common query patterns
CREATE INDEX IF NOT EXISTS idx_credits_customer_date ON credits(customer_id, application_date) WHERE is_deleted = false;
CREATE INDEX IF NOT EXISTS idx_customers_branch_date ON customers(branch_name, application_date) WHERE is_deleted = false;

-- Text search indexes (if using PostgreSQL full-text search)
CREATE INDEX IF NOT EXISTS idx_customers_name_search ON customers USING gin(to_tsvector('azerbaijani', first_name || ' ' || last_name || ' ' || father_name));
CREATE INDEX IF NOT EXISTS idx_pledges_description_search ON pledges USING gin(to_tsvector('azerbaijani', description));

-- Statistics and monitoring indexes
CREATE INDEX IF NOT EXISTS idx_credits_year_amount ON credits(year, amount) WHERE is_deleted = false;
CREATE INDEX IF NOT EXISTS idx_customers_branch_count ON customers(branch_name, is_deleted);

-- Performance monitoring: Create a function to analyze table statistics
CREATE OR REPLACE FUNCTION update_table_statistics()
RETURNS void AS $$
BEGIN
    ANALYZE lombard_users;
    ANALYZE customers;
    ANALYZE credits;
    ANALYZE pledges;
    ANALYZE tokens;
    ANALYZE lombard_roles;
    ANALYZE permissions;
    ANALYZE user_roles;
    ANALYZE role_permissions;
    ANALYZE customer_phones;
    ANALYZE pledge_items;
END;
$$ LANGUAGE plpgsql;

-- Create a scheduled job to update statistics (optional)
-- SELECT cron.schedule('update-stats', '0 2 * * *', 'SELECT update_table_statistics();'); 