-- Seed data migrated verbatim from the previous static src/data/profile.ts.
-- No facts invented: company names, job titles, dates, and copy are copied as-is.
-- Deterministic UUIDs are used (instead of gen_random_uuid() + RETURNING) purely so this
-- file can express many-to-many joins as plain INSERTs without CTEs.
-- NOTE: no `users` row is seeded here on purpose — the admin user is bootstrapped at
-- application startup from env vars (see Phase 3), never hardcoded in a migration.

-- ============================================================
-- profiles (singleton)
-- ============================================================
INSERT INTO profiles (
    id, name, title, headline, short_bio, long_bio, location, availability,
    relocation_status, email, linkedin_url, github_url, years_of_experience
) VALUES (
    '99999999-0000-0000-0000-000000000001',
    'Sai Krishna',
    'Senior Frontend Engineer',
    'React.js | TypeScript | Next.js | Micro Frontends | AI-Enabled Applications',
    $$Building scalable React and TypeScript applications across healthcare, AI and enterprise platforms.$$,
    $$I'm a Senior Frontend Engineer with 5+ years of experience building scalable, production-grade web applications using React.js and TypeScript across healthcare, AI-enabled, and enterprise SaaS platforms.

My focus areas are frontend architecture, microfrontend systems built with Vite Module Federation, API integration, reusable component design, testing, and performance optimization.

I currently own frontend delivery across a multi-portal, multi-tenant healthcare platform and an AI-powered software testing product, collaborating closely with backend and product teams from development through production — including integrating AI-powered capabilities such as Gemini and MedGemma into real product workflows.$$,
    'Hyderabad, India',
    'Open to Senior Frontend Engineer opportunities',
    'Open to international relocation',
    'saikrishs184@gmail.com',
    'https://www.linkedin.com/in/sai-krishna-b14804249',
    NULL,
    '5+ Years'
);

-- ============================================================
-- technologies
-- ============================================================
INSERT INTO technologies (id, name, category, featured, display_order) VALUES
('a0000000-0000-0000-0000-000000000001', 'React.js', 'Frontend', true, 1),
('a0000000-0000-0000-0000-000000000002', 'TypeScript', 'Frontend', true, 2),
('a0000000-0000-0000-0000-000000000003', 'JavaScript', 'Frontend', false, 3),
('a0000000-0000-0000-0000-000000000004', 'Next.js', 'Frontend', true, 4),
('a0000000-0000-0000-0000-000000000005', 'React Native', 'Frontend', false, 5),
('a0000000-0000-0000-0000-000000000006', 'i18next', 'Frontend', false, 6),
('a0000000-0000-0000-0000-000000000007', 'Micro Frontends', 'Architecture', true, 1),
('a0000000-0000-0000-0000-000000000008', 'Module Federation', 'Architecture', true, 2),
('a0000000-0000-0000-0000-000000000009', 'Vite', 'Architecture', false, 3),
('a0000000-0000-0000-0000-000000000010', 'Multi-Tenant Architecture', 'Architecture', false, 4),
('a0000000-0000-0000-0000-000000000011', 'Redux Toolkit', 'State & Data', false, 1),
('a0000000-0000-0000-0000-000000000012', 'Redux', 'State & Data', false, 2),
('a0000000-0000-0000-0000-000000000013', 'React Query', 'State & Data', false, 3),
('a0000000-0000-0000-0000-000000000014', 'Context API', 'State & Data', false, 4),
('a0000000-0000-0000-0000-000000000015', 'GraphQL', 'State & Data', false, 5),
('a0000000-0000-0000-0000-000000000016', 'React Hook Form', 'Forms & Testing', false, 1),
('a0000000-0000-0000-0000-000000000017', 'Yup', 'Forms & Testing', false, 2),
('a0000000-0000-0000-0000-000000000018', 'Jest', 'Forms & Testing', false, 3),
('a0000000-0000-0000-0000-000000000019', 'Vitest', 'Forms & Testing', false, 4),
('a0000000-0000-0000-0000-000000000020', 'React Testing Library', 'Forms & Testing', false, 5),
('a0000000-0000-0000-0000-000000000021', 'Material UI', 'UI', false, 1),
('a0000000-0000-0000-0000-000000000022', 'Tailwind CSS', 'UI', false, 2),
('a0000000-0000-0000-0000-000000000023', 'Bootstrap', 'UI', false, 3),
('a0000000-0000-0000-0000-000000000024', 'Chart.js', 'UI', false, 4),
('a0000000-0000-0000-0000-000000000025', 'REST APIs', 'Backend & API', false, 1),
('a0000000-0000-0000-0000-000000000026', 'Node.js', 'Backend & API', false, 2),
('a0000000-0000-0000-0000-000000000027', 'Java', 'Backend & API', false, 3),
('a0000000-0000-0000-0000-000000000028', 'PostgreSQL', 'Backend & API', false, 4),
('a0000000-0000-0000-0000-000000000029', 'MySQL', 'Backend & API', false, 5),
('a0000000-0000-0000-0000-000000000030', 'Firebase', 'Backend & API', false, 6),
('a0000000-0000-0000-0000-000000000031', 'Gemini', 'AI', true, 1),
('a0000000-0000-0000-0000-000000000032', 'MedGemma', 'AI', true, 2),
('a0000000-0000-0000-0000-000000000033', 'Git', 'Tools', false, 1),
('a0000000-0000-0000-0000-000000000034', 'Postman', 'Tools', false, 2),
('a0000000-0000-0000-0000-000000000035', 'Figma', 'Tools', false, 3),
('a0000000-0000-0000-0000-000000000036', 'Chrome DevTools', 'Tools', false, 4),
('a0000000-0000-0000-0000-000000000037', 'Docker', 'Tools', false, 5),
('a0000000-0000-0000-0000-000000000038', 'AWS', 'Tools', false, 6),
('a0000000-0000-0000-0000-000000000039', 'GitHub Actions', 'Tools', false, 7),
('a0000000-0000-0000-0000-000000000040', 'dotCMS', 'Tools', false, 8);
-- Note: source data listed "GraphQL" under both "State & Data" and "Backend & API" groups.
-- technologies.name is unique, so it's seeded once here (State & Data) since that's how
-- it's actually used across projects; the join table doesn't care which category it's filed under.
-- "React 19" (HealthPlex) and plain "React" (Tech Passport, Dental App) are normalized to the
-- single canonical "React.js" tag, which is the whole point of a reusable technology catalog.

-- ============================================================
-- projects
-- ============================================================
INSERT INTO projects (
    id, title, slug, description, company, project_type, categories, featured, status,
    display_order, live_url, is_private,
    case_study_challenge, case_study_architecture_note, case_study_key_areas, case_study_diagram_key
) VALUES
('b0000000-0000-0000-0000-000000000001', 'Ratna HealthPlex', 'ratna-healthplex',
 $$A multi-tenant healthcare platform built as 8 independently deployable micro-frontends — Admin, Auth, Physician, Nurse, Patient, Pharmacy, Laboratory, and Landing — composed via Vite Module Federation within a pnpm monorepo, sharing a common design system, authentication layer, and Redux store. Includes HIPAA/DPDP compliance tooling (breach management, consent management, DSAR) alongside clinical workflows like pharmacy dispensing and prescription management.$$,
 'Ratna Global Technologies', 'Unified Healthcare Platform', ARRAY['Healthcare','Enterprise'], true, 'PUBLISHED', 1,
 'https://ratnahealthplex.com/', false,
 $$Serve eight independently deployable applications — Admin, Auth, Physician, Nurse, Patient, Pharmacy, Laboratory, and Landing — from one platform, without duplicating code, while meeting HIPAA/DPDP compliance requirements for breach management, consent, and data subject access requests.$$,
 $$A pnpm monorepo composes all eight applications at runtime via Vite Module Federation, with every app sharing a common design system, authentication layer, and Redux store.$$,
 ARRAY['Micro Frontend Architecture','Vite Module Federation','Regulatory Compliance UI (HIPAA/DPDP)','pnpm Monorepo Tooling'],
 'healthplex'),

('b0000000-0000-0000-0000-000000000002', 'Ratna Test AI', 'ratna-test-ai',
 $$A React/TypeScript monorepo of 16+ independent testing microfrontends — spanning UI/UX, database, API, security, and compliance testing — built with pnpm and Vite Module Federation, supporting AI-assisted test generation, full-cycle execution, defect tracking, and CI/CD-integrated release workflows.$$,
 'Ratna Global Technologies', 'AI-Powered Software Testing Platform', ARRAY['AI','Enterprise'], true, 'PUBLISHED', 2,
 'https://ratnatest.ai/', false,
 $$Give test engineers a way to generate, execute, and track tests across UI, database, and API targets without hand-authoring every case from scratch.$$,
 $$An AI-assisted pipeline turns a requirement into an executable test, runs it across environments via distributed agents, and feeds results into defect tracking and CI/CD release workflows.$$,
 ARRAY['AI-Assisted Test Authoring','Distributed Test Execution','Self-Healing Locators','Micro Frontend Migration'],
 'testai'),

('b0000000-0000-0000-0000-000000000003', 'Dr. Basu Eyecare', 'dr-basu-eyecare',
 $$Onboarding of a multi-branch clinic client with multiple specialty service lines onto the shared HealthPlex multi-tenant platform — reusing its Front Office, Doctor Consultation, Lead Management CRM, Pharmacy, and Admin modules, including Reports, Notifications, and Download Center capabilities, and inheriting its existing MedGemma-powered eye-image review capability.$$,
 'Ratna Global Technologies', 'Multi-Branch Clinic Platform', ARRAY['Healthcare'], true, 'PUBLISHED', 3,
 NULL, true,
 $$Onboard a new multi-branch clinic client onto a shared platform without building a one-off system, while preserving strict tenant data isolation.$$,
 $$The clinic's tenant plugs into the same HealthPlex host application and shared modules — Front Office, Doctor Consultation, Lead Management CRM, Pharmacy, and Admin — isolated at the data layer, and inherits existing AI-assisted capabilities like MedGemma-powered eye-image review automatically.$$,
 ARRAY['Multi-Tenant Onboarding','Shared Module Reuse','Data Isolation','AI-Assisted Clinical Workflow'],
 'drbasu'),

('b0000000-0000-0000-0000-000000000004', 'PPBET', 'ppbet',
 $$Multi-brand sports-betting and casino platform spanning country-specific brands — including QuinnBet (Ireland), BeeBet (Japan), and PPBet Turkey — with real-time odds updates and personalized notifications, built on a shared reusable component library.$$,
 'Techmojo Solutions', 'Multi-Brand Betting Platform', ARRAY['Enterprise'], false, 'PUBLISHED', 4, NULL, false,
 NULL, NULL, ARRAY[]::text[], NULL),

('b0000000-0000-0000-0000-000000000005', 'DDRL', 'ddrl',
 $$Cross-platform property-search app built in React Native and Firebase, integrating Google Maps and real-time chat between buyers and agents. Partnered directly with the engineering team on UI requirements and design reviews throughout development.$$,
 'Techmojo Solutions', 'Real Estate Marketplace', ARRAY['Mobile'], false, 'PUBLISHED', 5, NULL, false,
 NULL, NULL, ARRAY[]::text[], NULL),

('b0000000-0000-0000-0000-000000000006', 'Marketing Management', 'marketing-management',
 $$Client-facing CRM platform built in React.js, Redux, TypeScript, and Material UI for managing clients, calls, meetings, and tasks. Covered core workflows with Jest test suites to guard against regressions.$$,
 'Protonshub Technologies', 'CRM Platform', ARRAY['Enterprise'], false, 'PUBLISHED', 6, NULL, false,
 NULL, NULL, ARRAY[]::text[], NULL),

('b0000000-0000-0000-0000-000000000007', 'Tech Passport', 'tech-passport',
 $$Skills-tracking platform built in React and Node.js, giving students test-based performance feedback, with admin tools for trainers, training plans, and assessments.$$,
 'Tanama Software Pvt Ltd', 'Skills-Tracking Platform', ARRAY['Enterprise'], false, 'PUBLISHED', 7, NULL, false,
 NULL, NULL, ARRAY[]::text[], NULL),

('b0000000-0000-0000-0000-000000000008', 'Dental App', 'dental-app',
 $$Appointment booking platform built in React and TypeScript, enabling doctor assignment and patient communication. Established initial frontend architecture and UI patterns as requirements evolved.$$,
 'Tanama Software Pvt Ltd', 'Clinic Appointment Platform', ARRAY['Healthcare'], false, 'PUBLISHED', 8, NULL, false,
 NULL, NULL, ARRAY[]::text[], NULL);

-- short_description for the non-case-study projects: their only source copy was a one-liner,
-- so it's stored as short_description rather than the long-form `description`.
UPDATE projects SET short_description = description, description = NULL
WHERE id IN (
  'b0000000-0000-0000-0000-000000000004',
  'b0000000-0000-0000-0000-000000000005',
  'b0000000-0000-0000-0000-000000000006',
  'b0000000-0000-0000-0000-000000000007',
  'b0000000-0000-0000-0000-000000000008'
);

-- project_highlights (only the 3 featured/case-study projects had a `contribution` list)
INSERT INTO project_highlights (project_id, text, display_order) VALUES
('b0000000-0000-0000-0000-000000000001', $$Built and refactored UI for HIPAA/DPDP-compliant Breach Management, Audit Management, Consent Management, and DSAR screens, integrating React Query-driven API layers with role-based access control.$$, 1),
('b0000000-0000-0000-0000-000000000001', $$Delivered end-to-end UI and API integration for the Pharmacy module's Prescription and Dispense screens, including barcode-scanning workflows for medication verification, and built its Dashboard from scratch with live operational metrics.$$, 2),
('b0000000-0000-0000-0000-000000000001', $$Integrated a MedGemma-powered image-review feature that flags clinical findings for doctor follow-up, and collaborated with backend engineers on tenant-aware APIs supporting the multi-tenant architecture.$$, 3),
('b0000000-0000-0000-0000-000000000001', $$Contributed to a CI/CD pipeline building per-app Docker images, pushing to AWS ECR, and auto-deploying via a GitOps workflow triggered on merge.$$, 4),
('b0000000-0000-0000-0000-000000000001', $$Also contributed Java-based backend changes supporting the platform's shared services, alongside primary frontend ownership.$$, 5),

('b0000000-0000-0000-0000-000000000002', $$Owned the UI/UX Testing micro-frontend end-to-end, migrating it from a monolithic React app into an independent Vite Module Federation remote, and built manual, recorded, and AI-generated test-case authoring and execution, along with its authentication/session handling and Axios API client.$$, 1),
('b0000000-0000-0000-0000-000000000002', $$Implemented cross-browser and multi-device test execution via distributed agent nodes, self-healing test locators, and parameterized/data-driven testing, along with reporting dashboards, audit logging, and project/team management features.$$, 2),
('b0000000-0000-0000-0000-000000000002', $$Migrated the Database Testing module into its own micro-frontend, integrating REST APIs for test execution and connection management across SQL, NoSQL, time-series, and graph databases, refactoring its state management to React hooks with a watch-based update pattern, and standardizing icon usage on FontAwesome to match the shared design system.$$, 3),
('b0000000-0000-0000-0000-000000000002', $$Contributed platform-level shell integration — routing, port configuration, and landing page setup — supporting federation across all 16 domain modules.$$, 4),
('b0000000-0000-0000-0000-000000000002', $$Also contributed Java-based backend changes supporting the platform's shared services, alongside primary frontend ownership.$$, 5),

('b0000000-0000-0000-0000-000000000003', $$Onboarded the clinic onto the shared multi-tenant platform, inheriting its existing MedGemma-powered eye-image review capability.$$, 1),
('b0000000-0000-0000-0000-000000000003', $$Extended shared Front Office, Doctor Consultation, Lead Management CRM, Pharmacy, and Admin modules, including Reports, Notifications, and Download Center capabilities.$$, 2),
('b0000000-0000-0000-0000-000000000003', $$This tenant runs on the same shared HealthPlex backend — including its Java-based services — that I also contribute to alongside primary frontend ownership.$$, 3);

-- project_technologies
INSERT INTO project_technologies (project_id, technology_id) VALUES
('b0000000-0000-0000-0000-000000000001','a0000000-0000-0000-0000-000000000001'),
('b0000000-0000-0000-0000-000000000001','a0000000-0000-0000-0000-000000000002'),
('b0000000-0000-0000-0000-000000000001','a0000000-0000-0000-0000-000000000009'),
('b0000000-0000-0000-0000-000000000001','a0000000-0000-0000-0000-000000000008'),
('b0000000-0000-0000-0000-000000000001','a0000000-0000-0000-0000-000000000011'),
('b0000000-0000-0000-0000-000000000001','a0000000-0000-0000-0000-000000000013'),
('b0000000-0000-0000-0000-000000000001','a0000000-0000-0000-0000-000000000021'),
('b0000000-0000-0000-0000-000000000001','a0000000-0000-0000-0000-000000000027'),

('b0000000-0000-0000-0000-000000000002','a0000000-0000-0000-0000-000000000001'),
('b0000000-0000-0000-0000-000000000002','a0000000-0000-0000-0000-000000000002'),
('b0000000-0000-0000-0000-000000000002','a0000000-0000-0000-0000-000000000009'),
('b0000000-0000-0000-0000-000000000002','a0000000-0000-0000-0000-000000000008'),
('b0000000-0000-0000-0000-000000000002','a0000000-0000-0000-0000-000000000031'),
('b0000000-0000-0000-0000-000000000002','a0000000-0000-0000-0000-000000000025'),
('b0000000-0000-0000-0000-000000000002','a0000000-0000-0000-0000-000000000027'),

('b0000000-0000-0000-0000-000000000003','a0000000-0000-0000-0000-000000000001'),
('b0000000-0000-0000-0000-000000000003','a0000000-0000-0000-0000-000000000002'),
('b0000000-0000-0000-0000-000000000003','a0000000-0000-0000-0000-000000000032'),
('b0000000-0000-0000-0000-000000000003','a0000000-0000-0000-0000-000000000010'),
('b0000000-0000-0000-0000-000000000003','a0000000-0000-0000-0000-000000000027'),

('b0000000-0000-0000-0000-000000000004','a0000000-0000-0000-0000-000000000001'),
('b0000000-0000-0000-0000-000000000004','a0000000-0000-0000-0000-000000000004'),
('b0000000-0000-0000-0000-000000000004','a0000000-0000-0000-0000-000000000040'),

('b0000000-0000-0000-0000-000000000005','a0000000-0000-0000-0000-000000000005'),
('b0000000-0000-0000-0000-000000000005','a0000000-0000-0000-0000-000000000030'),

('b0000000-0000-0000-0000-000000000006','a0000000-0000-0000-0000-000000000001'),
('b0000000-0000-0000-0000-000000000006','a0000000-0000-0000-0000-000000000012'),
('b0000000-0000-0000-0000-000000000006','a0000000-0000-0000-0000-000000000002'),
('b0000000-0000-0000-0000-000000000006','a0000000-0000-0000-0000-000000000021'),
('b0000000-0000-0000-0000-000000000006','a0000000-0000-0000-0000-000000000018'),

('b0000000-0000-0000-0000-000000000007','a0000000-0000-0000-0000-000000000001'),
('b0000000-0000-0000-0000-000000000007','a0000000-0000-0000-0000-000000000026'),

('b0000000-0000-0000-0000-000000000008','a0000000-0000-0000-0000-000000000001'),
('b0000000-0000-0000-0000-000000000008','a0000000-0000-0000-0000-000000000002');

-- ============================================================
-- experience
-- ============================================================
INSERT INTO experience (id, company, job_title, start_date, end_date, current, description, display_order, status) VALUES
('c0000000-0000-0000-0000-000000000001', 'Ratna Global Technologies', 'Member of Technical Staff II',
 '2025-10-01', NULL, true,
 $$Own frontend delivery across three concurrent products on a multi-tenant healthcare and AI-testing platform, architected as independently deployable microfrontends using Vite Module Federation.

- Multi-tenant healthcare platform (Ratna HealthPlex) built as 8 independently deployable micro-frontends using Vite Module Federation within a pnpm monorepo.
- AI-powered software testing platform (Ratna Test AI) with Gemini-assisted test-case generation, built on Vite Module Federation.
- MedGemma-powered medical image-review capability integrated into clinical workflows.
- Own frontend delivery end-to-end — architecture, delivery, and production ownership — across all three products.$$,
 1, 'PUBLISHED'),

('c0000000-0000-0000-0000-000000000002', 'Techmojo Solutions', 'Member of Technical Staff',
 '2023-12-01', '2025-03-01', false,
 $$Delivered a cross-platform real estate marketplace app and a multi-brand betting platform, partnering closely with the engineering team on UI requirements, design reviews, and release stability.$$,
 2, 'PUBLISHED'),

('c0000000-0000-0000-0000-000000000003', 'Protonshub Technologies', 'React JS Developer',
 '2022-05-01', '2023-02-01', false,
 $$Owned frontend development for a client-facing CRM platform, covering core workflows with Jest test suites.$$,
 3, 'PUBLISHED'),

('c0000000-0000-0000-0000-000000000004', 'Tanama Software Pvt Ltd', 'React JS Developer',
 '2020-03-01', '2022-05-01', false,
 $$Built a skills-tracking platform and a dental clinic appointment app, establishing initial frontend architecture and UI patterns as an early-career React developer.$$,
 4, 'PUBLISHED');

-- experience_projects
INSERT INTO experience_projects (experience_id, project_id) VALUES
('c0000000-0000-0000-0000-000000000001','b0000000-0000-0000-0000-000000000001'),
('c0000000-0000-0000-0000-000000000001','b0000000-0000-0000-0000-000000000003'),
('c0000000-0000-0000-0000-000000000001','b0000000-0000-0000-0000-000000000002'),
('c0000000-0000-0000-0000-000000000002','b0000000-0000-0000-0000-000000000005'),
('c0000000-0000-0000-0000-000000000002','b0000000-0000-0000-0000-000000000004'),
('c0000000-0000-0000-0000-000000000003','b0000000-0000-0000-0000-000000000006'),
('c0000000-0000-0000-0000-000000000004','b0000000-0000-0000-0000-000000000007'),
('c0000000-0000-0000-0000-000000000004','b0000000-0000-0000-0000-000000000008');

-- ============================================================
-- skills (replaces the old "Core Expertise" cards — one row per item, `category` = old card title)
-- ============================================================
INSERT INTO skills (id, name, category, featured, display_order, status) VALUES
('f0000000-0000-0000-0000-000000000001', 'React.js', 'Frontend Engineering', true, 1, 'PUBLISHED'),
('f0000000-0000-0000-0000-000000000002', 'TypeScript', 'Frontend Engineering', true, 2, 'PUBLISHED'),
('f0000000-0000-0000-0000-000000000003', 'JavaScript', 'Frontend Engineering', false, 3, 'PUBLISHED'),
('f0000000-0000-0000-0000-000000000004', 'Next.js', 'Frontend Engineering', true, 4, 'PUBLISHED'),
('f0000000-0000-0000-0000-000000000005', 'Micro Frontends', 'Frontend Architecture', true, 5, 'PUBLISHED'),
('f0000000-0000-0000-0000-000000000006', 'Module Federation', 'Frontend Architecture', true, 6, 'PUBLISHED'),
('f0000000-0000-0000-0000-000000000007', 'Reusable Component Architecture', 'Frontend Architecture', false, 7, 'PUBLISHED'),
('f0000000-0000-0000-0000-000000000008', 'Redux Toolkit', 'State & Data', false, 8, 'PUBLISHED'),
('f0000000-0000-0000-0000-000000000009', 'Redux', 'State & Data', false, 9, 'PUBLISHED'),
('f0000000-0000-0000-0000-000000000010', 'React Query', 'State & Data', false, 10, 'PUBLISHED'),
('f0000000-0000-0000-0000-000000000011', 'Context API', 'State & Data', false, 11, 'PUBLISHED'),
('f0000000-0000-0000-0000-000000000012', 'GraphQL', 'State & Data', false, 12, 'PUBLISHED'),
('f0000000-0000-0000-0000-000000000013', 'Jest', 'Testing', false, 13, 'PUBLISHED'),
('f0000000-0000-0000-0000-000000000014', 'Vitest', 'Testing', false, 14, 'PUBLISHED'),
('f0000000-0000-0000-0000-000000000015', 'React Testing Library', 'Testing', false, 15, 'PUBLISHED'),
('f0000000-0000-0000-0000-000000000016', 'Gemini', 'AI Integration', true, 16, 'PUBLISHED'),
('f0000000-0000-0000-0000-000000000017', 'MedGemma', 'AI Integration', true, 17, 'PUBLISHED'),
('f0000000-0000-0000-0000-000000000018', 'Healthcare platforms', 'Enterprise Applications', false, 18, 'PUBLISHED'),
('f0000000-0000-0000-0000-000000000019', 'Multi-tenant systems', 'Enterprise Applications', false, 19, 'PUBLISHED'),
('f0000000-0000-0000-0000-000000000020', 'SaaS applications', 'Enterprise Applications', false, 20, 'PUBLISHED');

-- ============================================================
-- engineering_focus
-- ============================================================
INSERT INTO engineering_focus (id, title, description, icon, featured, display_order, status) VALUES
('d0000000-0000-0000-0000-000000000001', 'Frontend Architecture',
 $$Independently deployable microfrontends, composed at runtime instead of one monolithic bundle. Runs across 3 concurrent products.$$,
 'microFrontends', true, 1, 'PUBLISHED'),
('d0000000-0000-0000-0000-000000000002', 'Modern React',
 $$Type-safe, component-driven UI shared across web and mobile surfaces.$$,
 NULL, false, 2, 'PUBLISHED'),
('d0000000-0000-0000-0000-000000000003', 'Data & State',
 $$Predictable state and data-fetching patterns across multi-portal applications.$$,
 NULL, false, 3, 'PUBLISHED'),
('d0000000-0000-0000-0000-000000000004', 'AI-Enabled Applications',
 $$Frontend integration of AI-powered workflows into real product surfaces — not model training. Live in production, not a prototype.$$,
 'ai', true, 4, 'PUBLISHED'),
('d0000000-0000-0000-0000-000000000005', 'Quality Engineering',
 $$Automated coverage that guards core workflows through every release.$$,
 'testing', false, 5, 'PUBLISHED'),
('d0000000-0000-0000-0000-000000000006', 'Production Engineering',
 $$Owned end-to-end — integration, performance, and accessibility — through to release.$$,
 NULL, false, 6, 'PUBLISHED');

-- engineering_focus_technologies (only linked where the tagged "tech" was a real reusable
-- technology, not a generic competency phrase like "Performance Optimization")
INSERT INTO engineering_focus_technologies (engineering_focus_id, technology_id) VALUES
('d0000000-0000-0000-0000-000000000001','a0000000-0000-0000-0000-000000000007'),
('d0000000-0000-0000-0000-000000000001','a0000000-0000-0000-0000-000000000008'),
('d0000000-0000-0000-0000-000000000001','a0000000-0000-0000-0000-000000000009'),
('d0000000-0000-0000-0000-000000000002','a0000000-0000-0000-0000-000000000001'),
('d0000000-0000-0000-0000-000000000002','a0000000-0000-0000-0000-000000000004'),
('d0000000-0000-0000-0000-000000000002','a0000000-0000-0000-0000-000000000002'),
('d0000000-0000-0000-0000-000000000002','a0000000-0000-0000-0000-000000000005'),
('d0000000-0000-0000-0000-000000000003','a0000000-0000-0000-0000-000000000011'),
('d0000000-0000-0000-0000-000000000003','a0000000-0000-0000-0000-000000000012'),
('d0000000-0000-0000-0000-000000000003','a0000000-0000-0000-0000-000000000013'),
('d0000000-0000-0000-0000-000000000003','a0000000-0000-0000-0000-000000000014'),
('d0000000-0000-0000-0000-000000000003','a0000000-0000-0000-0000-000000000015'),
('d0000000-0000-0000-0000-000000000004','a0000000-0000-0000-0000-000000000031'),
('d0000000-0000-0000-0000-000000000004','a0000000-0000-0000-0000-000000000032'),
('d0000000-0000-0000-0000-000000000005','a0000000-0000-0000-0000-000000000018'),
('d0000000-0000-0000-0000-000000000005','a0000000-0000-0000-0000-000000000019'),
('d0000000-0000-0000-0000-000000000005','a0000000-0000-0000-0000-000000000020'),
('d0000000-0000-0000-0000-000000000005','a0000000-0000-0000-0000-000000000016');
-- 'Production Engineering' intentionally has no linked technologies — its source tags
-- (API Integration, Performance Optimization, Responsive Design, Accessibility) are
-- competencies, not reusable technology tags.

-- ============================================================
-- ai_experience
-- ============================================================
INSERT INTO ai_experience (id, name, description, project_id, display_order, status) VALUES
('e0000000-0000-0000-0000-000000000001', 'Gemini',
 $$Powers automated test-case generation and full-cycle testing workflows on Ratna Test AI — I built the frontend and integrated the REST/GraphQL services that drive its test-execution and defect-tracking interfaces.$$,
 'b0000000-0000-0000-0000-000000000002', 1, 'PUBLISHED'),
('e0000000-0000-0000-0000-000000000002', 'MedGemma',
 $$Powers an image-review feature on Ratna HealthPlex and Dr. Basu Eyecare that flags findings for doctor follow-up — I integrated this capability into the product's clinical workflows.$$,
 'b0000000-0000-0000-0000-000000000001', 2, 'PUBLISHED');

INSERT INTO ai_experience_technologies (ai_experience_id, technology_id) VALUES
('e0000000-0000-0000-0000-000000000001','a0000000-0000-0000-0000-000000000031'),
('e0000000-0000-0000-0000-000000000001','a0000000-0000-0000-0000-000000000025'),
('e0000000-0000-0000-0000-000000000001','a0000000-0000-0000-0000-000000000015'),
('e0000000-0000-0000-0000-000000000002','a0000000-0000-0000-0000-000000000032');

INSERT INTO ai_experience_workflow_steps (ai_experience_id, label, description, display_order) VALUES
('e0000000-0000-0000-0000-000000000001', 'Requirement', 'A test requirement or user flow is defined.', 1),
('e0000000-0000-0000-0000-000000000001', 'AI Generation', 'Gemini generates candidate test cases from the requirement.', 2),
('e0000000-0000-0000-0000-000000000001', 'Execution', 'Tests run across browsers and devices via distributed agents.', 3),
('e0000000-0000-0000-0000-000000000001', 'Defect Tracking', 'Failures are logged and routed into CI/CD release workflows.', 4),
('e0000000-0000-0000-0000-000000000002', 'Image Captured', 'An eye-image is captured during a clinical visit.', 1),
('e0000000-0000-0000-0000-000000000002', 'MedGemma Analysis', 'The image is analyzed for notable findings.', 2),
('e0000000-0000-0000-0000-000000000002', 'Flagged for Review', 'Findings are surfaced to the doctor for follow-up.', 3);

-- ============================================================
-- site_features (feature toggles — Engineering Lab stays code, not content; see plan §1)
-- ============================================================
INSERT INTO site_features (feature_name, enabled, display_order) VALUES
('featured_projects', true, 1),
('case_studies', true, 2),
('engineering_focus', true, 3),
('ai_experience', true, 4),
('engineering_lab', true, 5),
('blog', false, 6),
('achievements', false, 7);
