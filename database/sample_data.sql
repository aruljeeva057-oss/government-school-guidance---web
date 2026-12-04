-- Seed data: every original link and image from the original website.
-- Admin users are NOT seeded here. The first admin is created by the backend from
-- the ADMIN_USERNAME / ADMIN_PASSWORD environment variables (password stored as a BCrypt hash).

-- ---------- Students (3 original profiles, image URLs unchanged) ----------
INSERT INTO students (name, college, achievement, description, image_url, display_order) VALUES
('Arul Jeeva', 'Indian Institute of Information Technology Kottayam (IIIT Kottayam)', 'JEE Main 2025',
 'Government School alumnus who cleared JEE Main 2025 and joined IIIT Kottayam.',
 'https://i.ibb.co/8n1CsdrK/Whats-App-Image-2025-12-26-at-11-03-46-AM.jpg', 1),
('Sharithkumar', NULL, NULL, NULL,
 'https://i.ibb.co/ch1d6ncn/Whats-App-Image-2026-05-08-at-10-07-06-AM.jpg', 2),
('Thrupathi', NULL, NULL, NULL,
 'https://i.ibb.co/rR8tkxLp/Whats-App-Image-2026-05-08-at-10-31-30-AM.jpg', 3);

-- ---------- Resources ----------
INSERT INTO resources (title, description, category, resource_type, resource_url) VALUES
('CBSE - Entrance Exams After Class 12 Guide 2025',
 'Official CBSE guide listing the entrance examinations available after Class 12.',
 'ENTRANCE_PDF', 'PDF',
 'https://www.cbse.gov.in/cbsenew/documents/Entrance_Exams_after_GUIDE_2025.pdf'),
('Malar Keni App',
 'Tamil Nadu School Education Department student app with learning material.',
 'APP', 'APP',
 'https://play.google.com/store/apps/details?id=in.gov.tnsedstudent.tnemis&pcampaignid=web_share'),
('4G Silver Academy Tamil',
 'Tamil-medium YouTube channel used for Mathematics, Physics and Chemistry.',
 'YOUTUBE', 'YOUTUBE_CHANNEL',
 'https://youtube.com/channel/UCrx-FlNM6BWOJvu3re6HH7w?si=7sBiRODFZz-GavBP'),
('Mathematics Kala',
 'YouTube channel for Mathematics.',
 'YOUTUBE', 'YOUTUBE_CHANNEL',
 'https://youtube.com/@mathematicskala?si=CL0Sr2eZxmLDKQIn'),
('MurugaMP',
 'YouTube channel for Physics.',
 'YOUTUBE', 'YOUTUBE_CHANNEL',
 'https://youtube.com/@murugamp?si=ea1GUxAjaWNdNR7A'),
('CHEMISTRYTEACHu',
 'YouTube channel for Chemistry.',
 'YOUTUBE', 'YOUTUBE_CHANNEL',
 'https://youtube.com/@chemistryteachu?si=Wg_jrOkXe70QNd2K'),
('JEE Mains on Instagram',
 'Instagram page with JEE Mains learning content.',
 'INSTAGRAM', 'INSTAGRAM',
 'https://www.instagram.com/jee___mains?utm_source=ig_web_button_share_sheet&igsh=ZDNlZDc0MzIxNw==');

-- ---------- Subject links (4G Silver Academy Tamil is stored once, linked to 3 subjects) ----------
INSERT INTO resource_subjects (resource_id, subject)
SELECT id, 'MATHEMATICS' FROM resources WHERE title = '4G Silver Academy Tamil';
INSERT INTO resource_subjects (resource_id, subject)
SELECT id, 'PHYSICS' FROM resources WHERE title = '4G Silver Academy Tamil';
INSERT INTO resource_subjects (resource_id, subject)
SELECT id, 'CHEMISTRY' FROM resources WHERE title = '4G Silver Academy Tamil';
INSERT INTO resource_subjects (resource_id, subject)
SELECT id, 'MATHEMATICS' FROM resources WHERE title = 'Mathematics Kala';
INSERT INTO resource_subjects (resource_id, subject)
SELECT id, 'PHYSICS' FROM resources WHERE title = 'MurugaMP';
INSERT INTO resource_subjects (resource_id, subject)
SELECT id, 'CHEMISTRY' FROM resources WHERE title = 'CHEMISTRYTEACHu';
INSERT INTO resource_subjects (resource_id, subject)
SELECT id, 'GENERAL' FROM resources WHERE title IN ('CBSE - Entrance Exams After Class 12 Guide 2025', 'Malar Keni App', 'JEE Mains on Instagram');

-- ---------- Site links ----------
INSERT INTO site_links (link_key, label, url) VALUES
('GOOGLE_MEET', 'Google Meet', 'https://meet.google.com/kvm-gbpy-upc'),
('INSTAGRAM_PERSONAL', 'Personal Instagram', 'https://www.instagram.com/arul__________20/'),
('WHATSAPP_COMMUNITY', 'WhatsApp Community', 'https://chat.whatsapp.com/JEzlMOlQ8Gg21sRbyiQFne');

-- ---------- How I Studied: editable placeholders (no personal facts invented) ----------
INSERT INTO study_content (section_title, content, display_order) VALUES
('My Government School Journey', 'Placeholder: write about your school days here. Who helped you, what the school environment was like, and what challenges you faced. Edit this section from the admin dashboard.', 1),
('Why I Chose JEE', 'Placeholder: explain in your own words why you decided to attempt JEE Main and what you wanted to achieve.', 2),
('How I Started Preparing', 'Placeholder: describe how and when you began, and what the first steps were.', 3),
('My Mathematics Preparation', 'Placeholder: share the books, topics, practice methods and videos you used for Mathematics.', 4),
('My Physics Preparation', 'Placeholder: share the books, topics, practice methods and videos you used for Physics.', 5),
('My Chemistry Preparation', 'Placeholder: share the books, topics, practice methods and videos you used for Chemistry.', 6),
('YouTube Learning Resources', 'Placeholder: explain how you used YouTube channels and which ones helped most. The full channel list is in the Study Resources section.', 7),
('Free Study Materials', 'Placeholder: list the free PDFs, apps and websites you used and how you used them.', 8),
('How I Used ChatGPT and AI Tools', 'Placeholder: describe how you used AI tools for doubts and learning, and the limits students should keep in mind.', 9),
('My Preparation Strategy', 'Placeholder: describe your own plan, schedule and revision method. Add only what you actually followed.', 10),
('Mistakes I Made', 'Placeholder: write the mistakes you made so other students can avoid them.', 11),
('Lessons I Learned', 'Placeholder: write the main lessons from your preparation journey.', 12),
('Advice for Government School Students', 'Placeholder: write your advice for students from Tamil Nadu Government Schools who dream of IITs, NITs and IIITs.', 13);
