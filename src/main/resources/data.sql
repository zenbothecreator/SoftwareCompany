-- Developers (ids 1..8)
INSERT INTO developer (name, email, specialization, experience, rating, hourly_rate, skills, created_at) VALUES
    ('Aigul Sadykova',      'aigul@devstudio.kg',  'BACKEND',  7, 4.8, 35.00, 'Java, Spring Boot, PostgreSQL, Kafka',    '2023-03-12 09:00:00'),
    ('Nurlan Imanaliev',    'nurlan@devstudio.kg', 'FRONTEND', 4, 4.5, 25.00, 'React, TypeScript, Tailwind CSS',         '2024-06-01 09:00:00'),
    ('Bakyt Asanov',        'bakyt@devstudio.kg',  'BACKEND',  3, 4.2, 20.00, 'Java, Spring, REST, SQL',                 '2025-09-15 09:00:00'),
    ('Elnura Osmonova',     'elnura@devstudio.kg', 'QA',       5, 4.6, 18.00, 'Selenium, JUnit, Postman, Cypress',       '2024-01-20 09:00:00'),
    ('Timur Alymbekov',     'timur@devstudio.kg',  'DEVOPS',   9, 4.9, 40.00, 'Docker, Kubernetes, AWS, GitHub Actions', '2022-11-02 09:00:00'),
    ('Adil Kubanychbekov',  'adil@devstudio.kg',   'BACKEND',  2, 4.7, 24.50, 'Kotlin, Spring Boot, Redis',              '2025-09-01 09:00:00'),
    ('Aizada Toktogulova',  'aizada@devstudio.kg', 'MOBILE',   6, 4.7, 32.00, 'Flutter, Kotlin, Swift, Firebase',        '2023-07-10 09:00:00'),
    ('Kanat Abdyrakhmanov', 'kanat@devstudio.kg',  'FRONTEND', 1, 4.1, 15.00, 'Vue.js, JavaScript, Figma',               '2026-02-01 09:00:00');

-- Clients (ids 1..5), password "client123" hashed with PBKDF2-SHA256
INSERT INTO client (name, email, company, phone, password_hash, created_at) VALUES
    ('Aibek Mamatov',     'aibek@tezpay.kg', 'TezPay',       '+996 555 100 201', 'pbkdf2_sha256$65536$eF2iEblBIAAXfUTIuuCMRQ==$d9rMlYu+5ibhh9PrLPHnXH08wFAaOTlCH4dnrfNU1XE=', '2026-09-01 10:00:00'),
    ('Gulnara Usenova',   'gulnara@bank.kg', 'Bishkek Bank', '+996 555 100 202', 'pbkdf2_sha256$65536$YGxqEWKXUBZCn23wsdnaSQ==$1vKD+Wsv6dBngsmCvGR9QwITjNg7GHDKGj7bbBRAxEY=', '2026-09-10 10:00:00'),
    ('Meerim Bekova',     'meerim@edu.kg',   'EduKG',        '+996 555 100 203', 'pbkdf2_sha256$65536$8/InP/zEBZ9gqfhEzfAnfw==$bzZgpjM8Zg+Qhd2Sj+BLZeUaLFtF74WCrjbE/mx5pOQ=', '2026-12-08 10:00:00'),
    ('Ruslan Tashiev',    'ruslan@agro.kg',  'AgroTrade',    '+996 555 100 204', 'pbkdf2_sha256$65536$pYVB8kKfxhGx13CQovlbxw==$ZTKw+TY1YD9AzI0OeLqqX2ZZ4gHEu4njKOqowP9T1QA=', '2026-11-12 10:00:00'),
    ('Daniyar Joldoshev', 'daniyar@taxi.kg', 'CityTaxi',     '+996 555 100 205', 'pbkdf2_sha256$65536$goFeS443cDsN5NFwsQP6Cw==$Mvr3Rg5LhbNw+qoqj0tSiB2BhMgQ+uII9E1I4e6LooE=', '2026-08-01 10:00:00');

-- Projects (ids 1..5)
INSERT INTO project (client_id, name, description, budget, status, deadline, created_at) VALUES
    (2, 'Mobile Banking App',     'A banking application for Android and iOS with secure login, card management and instant transfers.', 15000.00, 'ACTIVE',    '2027-04-30', '2026-10-01 12:00:00'),
    (1, 'TezPay Payment Gateway', 'Payment gateway for online merchants: card payments, refunds and a merchant dashboard.',              10000.00, 'ACTIVE',    '2027-02-28', '2026-10-20 12:00:00'),
    (3, 'EduKG Learning Portal',  'Online learning portal for schools: courses, video lessons, quizzes and progress tracking.',           8000.00,  'PENDING',   '2027-06-01', '2026-12-10 12:00:00'),
    (5, 'CityTaxi Driver App',    'Mobile app for taxi drivers: orders, navigation and daily earnings.',                                  6000.00,  'COMPLETED', '2026-11-30', '2026-08-15 12:00:00'),
    (4, 'AgroTrade Marketplace',  'B2B marketplace connecting farmers with wholesale buyers across Central Asia.',                       12000.00, 'ACTIVE',    '2027-05-15', '2026-11-15 12:00:00');

-- Project teams (N:M)
INSERT INTO project_developer (project_id, developer_id, joined_at) VALUES
    (1, 1, '2026-10-02 09:00:00'), (1, 7, '2026-10-02 09:05:00'), (1, 2, '2026-10-02 09:10:00'),
    (1, 4, '2026-10-03 09:00:00'), (1, 5, '2026-10-03 09:05:00'),
    (2, 3, '2026-10-21 09:00:00'), (2, 2, '2026-10-21 09:05:00'),
    (4, 7, '2026-08-16 09:00:00'), (4, 4, '2026-08-16 09:05:00'),
    (5, 6, '2026-11-16 09:00:00'), (5, 8, '2026-11-16 09:05:00');

-- Tasks (ids 1..10); cost = estimated_hours x developer's hourly rate at assignment time
INSERT INTO task (project_id, developer_id, title, description, estimated_hours, cost, status, created_at, completed_at) VALUES
    (1, 1, 'Develop authentication API', 'JWT-based login, refresh tokens and 2FA via SMS.',           24, 840.00,  'DONE',        '2026-10-02 10:00:00', '2026-10-20 18:00:00'),
    (1, 7, 'Build mobile app screens',   'Home, cards, transfers and history screens in Flutter.',     40, 1280.00, 'IN_PROGRESS', '2026-10-05 10:00:00', NULL),
    (1, 4, 'Prepare test cases',         'Regression suite for login and transfers.',                  16, 288.00,  'TODO',        '2026-10-06 10:00:00', NULL),
    (1, 5, 'Set up CI/CD pipeline',      'GitHub Actions build, tests and deployment to staging.',     12, 480.00,  'DONE',        '2026-10-03 10:00:00', '2026-10-09 18:00:00'),
    (2, 3, 'Payment API integration',    'Visa / Mastercard acquiring API, refunds and webhooks.',     30, 600.00,  'IN_PROGRESS', '2026-10-22 10:00:00', NULL),
    (2, 2, 'Merchant dashboard UI',      'Transactions table, filters and payout reports.',            20, 500.00,  'TODO',        '2026-10-23 10:00:00', NULL),
    (4, 7, 'Driver app MVP',             'Order feed, map navigation and earnings screen.',            60, 1920.00, 'DONE',        '2026-08-17 10:00:00', '2026-10-30 18:00:00'),
    (4, 4, 'Load testing',               'Simulate 5 000 concurrent drivers.',                         10, 180.00,  'DONE',        '2026-10-25 10:00:00', '2026-11-05 18:00:00'),
    (5, 6, 'Product catalogue backend',  'Products, categories, search and price lists.',              28, 686.00,  'TODO',        '2026-11-17 10:00:00', NULL),
    (5, 8, 'Landing page for farmers',   'Marketing landing page with registration form.',             16, 240.00,  'IN_PROGRESS', '2026-11-18 10:00:00', NULL);

-- Tickets (ids 1..6)
INSERT INTO ticket (project_id, title, description, specialization, priority, status, task_id, created_at) VALUES
    (1, 'Login is down on Android 15',      'Users on Android 15 get "session expired" right after login.', 'BACKEND',  'CRITICAL', 'OPEN',     NULL, '2026-12-14 08:30:00'),
    (2, 'Add Apple Pay support',            'Merchants ask for Apple Pay on the checkout page.',            'BACKEND',  'NORMAL',   'OPEN',     NULL, '2026-12-11 14:00:00'),
    (1, 'Broken layout on transfer screen', 'Amount field overlaps the keyboard on small screens.',         'FRONTEND', 'HIGH',     'OPEN',     NULL, '2026-12-13 11:15:00'),
    (5, 'Slow reports page',                'The sales report takes more than 10 seconds to open.',         'BACKEND',  'HIGH',     'OPEN',     NULL, '2026-12-12 16:40:00'),
    (3, 'Kyrgyz language support',          'The portal must be available in Kyrgyz and Russian.',          'FRONTEND', 'NORMAL',   'OPEN',     NULL, '2026-12-10 13:00:00'),
    (2, 'Rewrite everything in Rust',       'Just because.',                                               'BACKEND',  'LOW',      'REJECTED', NULL, '2026-11-02 09:00:00');
