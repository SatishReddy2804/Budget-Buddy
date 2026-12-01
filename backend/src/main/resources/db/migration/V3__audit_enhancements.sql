-- Budget Buddy Schema & Seed Enhancements V3 (PostgreSQL)
-- Idempotent migration for receipt duplicate hashing, payment method, and all 13 PEACE opportunity categories

ALTER TABLE receipts ADD COLUMN IF NOT EXISTS file_hash VARCHAR(64) NULL;
ALTER TABLE receipts ADD COLUMN IF NOT EXISTS payment_method VARCHAR(50) NULL;

CREATE INDEX IF NOT EXISTS idx_receipts_user_hash ON receipts (user_id, file_hash);

-- Seed additional PEACE opportunity categories idempotently
INSERT INTO opportunities (category, title, description, why_it_matches, required_capital, required_skills, learning_curve_weeks, time_to_first_revenue_weeks, daily_hours_required, min_monthly_revenue, max_monthly_revenue, operating_expenses, market_competition, location_type, risk_level, evidence_sources, confidence_score)
SELECT 'DIGITAL_PRODUCTS', 'Productivity Templates & Micro-Toolkits',
       'Create and sell Notion workspaces, Excel financial trackers, and developer boilerplate templates on digital marketplaces.',
       'Low upfront cost with scalable digital distribution and zero inventory overhead.',
       500.00, 'Notion, Excel/Google Sheets, Product Design, Gumroad/Marketing', 4, 6, 2.0,
       8000.00, 40000.00, 500.00, 'HIGH', 'REMOTE', 'LOW',
       'Creator economy benchmark estimates 2024-2025', 0.82
WHERE NOT EXISTS (SELECT 1 FROM opportunities WHERE title = 'Productivity Templates & Micro-Toolkits');

INSERT INTO opportunities (category, title, description, why_it_matches, required_capital, required_skills, learning_curve_weeks, time_to_first_revenue_weeks, daily_hours_required, min_monthly_revenue, max_monthly_revenue, operating_expenses, market_competition, location_type, risk_level, evidence_sources, confidence_score)
SELECT 'SMALL_BUSINESS', 'Neighborhood E-Commerce & Micro-Fulfillment',
       'Launch a lean regional specialty store or WhatsApp-first local delivery service for curated daily essentials or homemade foods.',
       'Low-capital local commerce leveraging existing neighborhood trust and WhatsApp Business catalogs.',
       15000.00, 'Inventory Management, WhatsApp Business, Local Logistics, Basic Bookkeeping', 4, 6, 4.5,
       20000.00, 70000.00, 8000.00, 'MEDIUM', 'ONSITE', 'MEDIUM',
       'MSME micro-retail unit economics estimates', 0.84
WHERE NOT EXISTS (SELECT 1 FROM opportunities WHERE title = 'Neighborhood E-Commerce & Micro-Fulfillment');

INSERT INTO opportunities (category, title, description, why_it_matches, required_capital, required_skills, learning_curve_weeks, time_to_first_revenue_weeks, daily_hours_required, min_monthly_revenue, max_monthly_revenue, operating_expenses, market_competition, location_type, risk_level, evidence_sources, confidence_score)
SELECT 'CONSULTING', 'Career Portfolio & Resume Advisory',
       'Help students and mid-career professionals optimize LinkedIn profiles, GitHub portfolios, and ATS-friendly resumes.',
       'Strong demand among fresh graduates and job switchers seeking structured career positioning.',
       0.00, 'Technical Recruiting Insight, ATS Formatting, LinkedIn Optimization, Communication', 3, 4, 2.0,
       12000.00, 45000.00, 300.00, 'MEDIUM', 'REMOTE', 'LOW',
       'Career coaching market estimates', 0.85
WHERE NOT EXISTS (SELECT 1 FROM opportunities WHERE title = 'Career Portfolio & Resume Advisory');

INSERT INTO opportunities (category, title, description, why_it_matches, required_capital, required_skills, learning_curve_weeks, time_to_first_revenue_weeks, daily_hours_required, min_monthly_revenue, max_monthly_revenue, operating_expenses, market_competition, location_type, risk_level, evidence_sources, confidence_score)
SELECT 'REMOTE_SUPPORT', 'Remote Customer Success & SaaS Onboarding',
       'Guide SaaS customers through onboarding, troubleshoot product workflows, and manage helpdesk queues remotely.',
       'Entry-accessible remote role requiring strong communication and structured problem-solving.',
       0.00, 'CRM/Helpdesk Tools, Written Communication, SaaS Workflows, Troubleshooting', 4, 8, 5.0,
       22000.00, 52000.00, 400.00, 'MEDIUM', 'REMOTE', 'LOW',
       'Remote SaaS support compensation surveys', 0.89
WHERE NOT EXISTS (SELECT 1 FROM opportunities WHERE title = 'Remote Customer Success & SaaS Onboarding');

INSERT INTO opportunities (category, title, description, why_it_matches, required_capital, required_skills, learning_curve_weeks, time_to_first_revenue_weeks, daily_hours_required, min_monthly_revenue, max_monthly_revenue, operating_expenses, market_competition, location_type, risk_level, evidence_sources, confidence_score)
SELECT 'OTHER_INCOME', 'QA Testing, Localization & Data Annotation',
       'Perform structured manual QA testing, regional language localization, and AI dataset evaluation for global platforms.',
       'Accessible flexible hours requiring attention to detail and regional language fluency.',
       0.00, 'Attention to Detail, Bug Reporting, Bilingual Fluency, Basic Web Literacy', 2, 3, 2.0,
       10000.00, 32000.00, 200.00, 'HIGH', 'REMOTE', 'LOW',
       'Crowdtesting and localization platform rate estimates', 0.83
WHERE NOT EXISTS (SELECT 1 FROM opportunities WHERE title = 'QA Testing, Localization & Data Annotation');
