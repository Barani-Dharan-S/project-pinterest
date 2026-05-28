-- Create database
CREATE DATABASE IF NOT EXISTS pinterest_automation;

-- Use the database
\c pinterest_automation

-- Create roles table
CREATE TABLE roles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(50) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create role_permissions table
CREATE TABLE role_permissions (
    role_id UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    permission VARCHAR(100) NOT NULL,
    PRIMARY KEY (role_id, permission)
);

-- Create users table
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    is_active BOOLEAN NOT NULL DEFAULT true,
    is_verified BOOLEAN NOT NULL DEFAULT false,
    verification_token VARCHAR(255),
    phone_number VARCHAR(20),
    profile_image_url VARCHAR(500),
    bio TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP,
    deleted_at TIMESTAMP,
    INDEX idx_user_email (email),
    INDEX idx_user_username (username)
);

-- Create user_roles join table
CREATE TABLE user_roles (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id),
    INDEX idx_user_roles_user (user_id),
    INDEX idx_user_roles_role (role_id)
);

-- Create pinterest_accounts table
CREATE TABLE pinterest_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    pinterest_user_id VARCHAR(255) NOT NULL,
    username VARCHAR(100),
    access_token VARCHAR(500) NOT NULL UNIQUE,
    refresh_token VARCHAR(500),
    token_expires_at TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT true,
    board_id VARCHAR(255),
    board_name VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_synced_at TIMESTAMP,
    INDEX idx_pinterest_account_user (user_id),
    INDEX idx_pinterest_account_token (access_token)
);

-- Create generated_content table
CREATE TABLE generated_content (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    niche VARCHAR(100) NOT NULL,
    topic VARCHAR(255) NOT NULL,
    style VARCHAR(100),
    target_audience VARCHAR(255),
    title VARCHAR(500) NOT NULL,
    description TEXT,
    hashtags TEXT,
    image_prompt TEXT,
    keywords TEXT,
    cta VARCHAR(255),
    virality_score DECIMAL(3,2),
    seo_score DECIMAL(3,2),
    is_duplicate BOOLEAN NOT NULL DEFAULT false,
    image_url VARCHAR(500),
    status VARCHAR(50) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_content_user (user_id),
    INDEX idx_content_niche (niche),
    INDEX idx_content_created_at (created_at)
);

-- Create scheduled_posts table
CREATE TABLE scheduled_posts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    content_id UUID NOT NULL REFERENCES generated_content(id) ON DELETE CASCADE,
    pinterest_account_id UUID REFERENCES pinterest_accounts(id),
    scheduled_at TIMESTAMP NOT NULL,
    posted_at TIMESTAMP,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    pinterest_pin_id VARCHAR(255),
    error_message TEXT,
    retry_count INTEGER NOT NULL DEFAULT 0,
    max_retries INTEGER NOT NULL DEFAULT 3,
    last_retry_at TIMESTAMP,
    engagement_count BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_scheduled_user (user_id),
    INDEX idx_scheduled_status (status),
    INDEX idx_scheduled_date (scheduled_at)
);

-- Create prompt_templates table
CREATE TABLE prompt_templates (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    name VARCHAR(255) NOT NULL,
    prompt_type VARCHAR(50) NOT NULL,
    template TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    is_active BOOLEAN NOT NULL DEFAULT true,
    description TEXT,
    is_global BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_prompt_user (user_id),
    INDEX idx_prompt_type (prompt_type)
);

-- Create ai_usage_logs table
CREATE TABLE ai_usage_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    request_type VARCHAR(50) NOT NULL,
    model VARCHAR(100) NOT NULL,
    prompt_tokens INTEGER NOT NULL,
    completion_tokens INTEGER NOT NULL,
    total_tokens INTEGER NOT NULL,
    cost DECIMAL(10,6) NOT NULL,
    status VARCHAR(50) NOT NULL,
    error_message TEXT,
    response_time_ms BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_ai_usage_user (user_id),
    INDEX idx_ai_usage_date (created_at)
);

-- Create analytics table
CREATE TABLE analytics (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    metric_date TIMESTAMP NOT NULL,
    total_posts BIGINT NOT NULL DEFAULT 0,
    successful_posts BIGINT NOT NULL DEFAULT 0,
    failed_posts BIGINT NOT NULL DEFAULT 0,
    total_engagement BIGINT NOT NULL DEFAULT 0,
    total_saves BIGINT NOT NULL DEFAULT 0,
    total_clicks BIGINT NOT NULL DEFAULT 0,
    total_impressions BIGINT NOT NULL DEFAULT 0,
    average_engagement_rate DECIMAL(5,2),
    top_performing_niche VARCHAR(100),
    api_usage_cost DECIMAL(10,6),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_analytics_user (user_id),
    INDEX idx_analytics_date (metric_date)
);

-- Insert default roles
INSERT INTO roles (name, description) VALUES
('ADMIN', 'Administrator with full access'),
('USER', 'Regular user with limited access'),
('MODERATOR', 'Content moderator');

-- Insert default prompt templates
INSERT INTO prompt_templates (name, prompt_type, template, is_global, is_active) VALUES
(
    'Default Title Generation',
    'TITLE_GENERATION',
    'Generate a compelling Pinterest pin title for {{niche}} niche with topic {{topic}}. Style: {{style}}. Target audience: {{targetAudience}}. Keep it under 100 characters.',
    true,
    true
),
(
    'Default Description Generation',
    'DESCRIPTION_GENERATION',
    'Create an SEO-optimized description for a Pinterest pin in {{niche}} niche about {{topic}}. Target: {{targetAudience}}. Use relevant keywords and keep it engaging.',
    true,
    true
),
(
    'Default Hashtag Generation',
    'HASHTAG_GENERATION',
    'Generate 10-15 relevant Pinterest hashtags for {{niche}} niche with topic {{topic}}. Format as #hashtag #hashtag.',
    true,
    true
),
(
    'Default Image Prompt Generation',
    'IMAGE_PROMPT_GENERATION',
    'Create a detailed image prompt for DALL-E or Midjourney for a Pinterest pin about {{topic}} in {{niche}} niche. Style: {{style}}. Make it vivid and descriptive.',
    true,
    true
),
(
    'Default SEO Keyword Generation',
    'SEO_KEYWORD_GENERATION',
    'Generate top 20 SEO keywords for Pinterest search optimization related to {{niche}} and {{topic}}. Include long-tail keywords.',
    true,
    true
),
(
    'Default Virality Scoring',
    'VIRALITY_SCORING',
    'Rate the virality potential of this pin on a scale of 0-100 based on title, description, and hashtags. Consider Pinterest trends and engagement potential.',
    true,
    true
);
