-- JobSite v5 demo data. Run AFTER starting the app once (it upgrades the database).
-- Every demo account uses the password: demo1234
USE jobsite;
SET NAMES utf8mb4;
DELETE FROM users WHERE email IN ('aarav@demo.in','riya@demo.in','kabir@demo.in','hr@acmetech.in','jobs@pixelloop.in');
INSERT INTO users(name,email,password_hash,salt,role,company_name,username,headline,city,college,degree,grad_year,skills,bio,is_private,open_to_work,lang,theme,accent,industry,company_size,website,github,linkedin,languages,profile_done,discoverable,likes_visible) VALUES('Aarav Mehta','aarav@demo.in','pbkdf2$120000$Zu/fBgR6vnGA7gIK5wNnV2a11tbg0jgVECZWVc1bttY=','5krZFQ+DcWsW81sDtIMnDQ==','STUDENT',NULL,'aarav.codes','Final year B.Tech CSE · Java & Spring Boot','Haridwar','Gurukul Kangri University','B.Tech CSE',2026,'Java, Spring Boot, MySQL, REST API, Git','Building backend apps with Java. Looking for a backend internship.',0,1,'en','light','purple',NULL,NULL,NULL,'https://github.com/aarav-demo','https://linkedin.com/in/aarav-demo','Hindi, English',1,1,1);
SET @u0 = LAST_INSERT_ID();
INSERT INTO users(name,email,password_hash,salt,role,company_name,username,headline,city,college,degree,grad_year,skills,bio,is_private,open_to_work,lang,theme,accent,industry,company_size,website,github,linkedin,languages,profile_done,discoverable,likes_visible) VALUES('Riya Sharma','riya@demo.in','pbkdf2$120000$K8dSZ5eUU17qjzeIJWZ8W9mA3D8YN3QtGkYMqLon4EQ=','kKqkth6xvEt5esb5bNrlwQ==','STUDENT',NULL,'riya.designs','UI/UX designer · Figma · React','Delhi','Delhi University','B.Sc Computer Science',2025,'Figma, UI Design, React, CSS, HTML','I design clean, friendly interfaces and build them in React.',1,1,'hi','dark','pink',NULL,NULL,NULL,'https://github.com/riya-demo',NULL,'Hindi, English',1,1,1);
SET @u1 = LAST_INSERT_ID();
INSERT INTO users(name,email,password_hash,salt,role,company_name,username,headline,city,college,degree,grad_year,skills,bio,is_private,open_to_work,lang,theme,accent,industry,company_size,website,github,linkedin,languages,profile_done,discoverable,likes_visible) VALUES('Kabir Singh','kabir@demo.in','pbkdf2$120000$FE+wUCCMKZ18YlAZ3h1XKovKMrV7/5Yw24WMe9Mo7HA=','VtVx/9ZOK2sRPrKzgj91Zg==','STUDENT',NULL,'kabir.data','Data analyst in the making · Python · Power BI','Dehradun','Graphic Era University','BCA',2026,'Python, Pandas, SQL, Power BI, Excel','Turning messy data into dashboards.',0,0,'en','light','blue',NULL,NULL,NULL,'https://github.com/kabir-demo',NULL,'Hindi, English',1,1,1);
SET @u2 = LAST_INSERT_ID();
INSERT INTO users(name,email,password_hash,salt,role,company_name,username,headline,city,college,degree,grad_year,skills,bio,is_private,open_to_work,lang,theme,accent,industry,company_size,website,github,linkedin,languages,profile_done,discoverable,likes_visible) VALUES('Neha Kapoor','hr@acmetech.in','pbkdf2$120000$yqhc2pQKfEqCovs/hYnduPa942V6AzH1Bk9e7wQpCBc=','yVdXuuo6cNx3SJgx7HZ4Jg==','EMPLOYER','Acme Tech','acmetech','We build payment apps for small businesses','Pune',NULL,NULL,NULL,NULL,'Acme Tech helps 20,000 small shops accept UPI payments. We hire freshers who love to build.',0,0,'en','light','purple','IT / Software','51-200','https://acmetech.example',NULL,'https://linkedin.com/company/acme-demo','Hindi, English',1,1,1);
SET @u3 = LAST_INSERT_ID();
INSERT INTO users(name,email,password_hash,salt,role,company_name,username,headline,city,college,degree,grad_year,skills,bio,is_private,open_to_work,lang,theme,accent,industry,company_size,website,github,linkedin,languages,profile_done,discoverable,likes_visible) VALUES('Rohan Verma','jobs@pixelloop.in','pbkdf2$120000$rSco36ZSzuyQs6sEHSwJuFrgL0VCjIsU3vQCheIi9Qc=','0JEQFo/dniMV9IlZUb+OiA==','EMPLOYER','PixelLoop Studio','pixelloop','Design & frontend studio','Bengaluru',NULL,NULL,NULL,NULL,'Small design studio working with startups across India.',0,0,'en','light','orange','Startup','11-50','https://pixelloop.example',NULL,NULL,'Hindi, English',1,1,1);
SET @u4 = LAST_INSERT_ID();
INSERT INTO jobs(employer_id,title,description,job_type,location,salary_min,salary_max,required_skills,last_date) VALUES
(@u3,'Java Developer','Build REST APIs for our payments app with Spring Boot and MySQL.','INTERNSHIP','Pune / Remote',15000,20000,'Java, Spring Boot, MySQL, REST API',DATE_ADD(CURDATE(),INTERVAL 25 DAY)),
(@u3,'Data Analyst','Analyse merchant data and build Power BI dashboards.','FULL_TIME','Pune',35000,50000,'SQL, Python, Power BI, Excel',DATE_ADD(CURDATE(),INTERVAL 18 DAY)),
(@u4,'UI/UX Designer','Design web and mobile screens for startup clients.','INTERNSHIP','Bengaluru / Remote',12000,18000,'Figma, UI Design, UX Research',DATE_ADD(CURDATE(),INTERVAL 30 DAY)),
(@u4,'Frontend Developer','Turn Figma designs into React apps.','FULL_TIME','Bengaluru',40000,60000,'React, JavaScript, CSS, HTML',DATE_ADD(CURDATE(),INTERVAL 12 DAY));
INSERT INTO projects(user_id,title,description,tech_tags,link) VALUES
(@u0,'JobSite Portal','Internship & job portal with skill match %, follow system and Hindi/English.','Java, JSP/Servlets, MySQL','https://github.com/aarav-demo/jobsite'),
(@u0,'Library API','REST API for a college library with JWT login.','Spring Boot, MySQL, REST API','https://github.com/aarav-demo/library'),
(@u1,'Food App Redesign','Redesigned a food delivery app for faster ordering.','Figma, UI Design',NULL),
(@u2,'Sales Dashboard','Power BI dashboard for a local shop''s monthly sales.','Power BI, Excel, SQL',NULL);
INSERT INTO thoughts(user_id,content,tags) VALUES
(@u0,'Finally deployed my first Spring Boot API! #java #springboot',',java,springboot,'),
(@u3,'We are hiring Java interns in Pune. Salary is right there in the post. #hiring #java',',hiring,java,'),
(@u2,'Learned window functions in SQL today, game changer. #sql',',sql,'),
(@u1,'आज Figma में नया design system बनाया #design #figma',',design,figma,'),
(@u4,'Looking for designers who love clean UI #hiring #design',',hiring,design,');
INSERT INTO follows(follower_id,following_id,status) VALUES (@u0,@u3,'ACCEPTED'),(@u2,@u0,'ACCEPTED'),(@u0,@u1,'ACCEPTED'),(@u3,@u0,'ACCEPTED'),(@u2,@u1,'PENDING'),(@u1,@u4,'ACCEPTED');
INSERT INTO likes(thought_id,user_id) SELECT id, @u2 FROM thoughts WHERE user_id IN (@u0,@u3);
INSERT INTO applications(job_id,student_id,note,match_percent,status) SELECT id,@u0,'I have built two Spring Boot projects.',100,'SHORTLISTED' FROM jobs WHERE employer_id=@u3 AND title='Java Developer';
