# JobSite v5 – Student Internship & Job Portal
Stack: HTML, CSS, JSP, Java Servlets, JDBC, MySQL (Maven + Jetty)

## How to run
1. `mysql -u root < sql/schema.sql`   (only the first time, creates the `jobsite` database)
2. `mvn jetty:run`   → open http://localhost:8080
   On every start the app upgrades the database by itself (`Migrator.java`): it adds the new
   tables and columns only if they are missing. Your old users, jobs and posts stay as they are.
   (`sql/social.sql` is no longer needed; the migrator creates those tables too.)
3. Optional, for the demo: after step 2 has run once, load ready-made accounts:
   `mysql -u root < sql/demo-data.sql`

MySQL user/password: edit `src/main/resources/db.properties` (default: root, empty password).

### Demo accounts (password for all: `demo1234`)
| Email | Role | Shows |
|---|---|---|
| aarav@demo.in | Student | Open to work, projects, shortlisted application |
| riya@demo.in | Student | **Private account**, Hindi + dark mode |
| kabir@demo.in | Student | Sent a follow request to Riya (pending) |
| hr@acmetech.in | Employer | Jobs, applicants |
| jobs@pixelloop.in | Employer | Design jobs |

## Modules
- Auth (student / employer), role-based dashboards
- Employer: post job (salary mandatory), **edit job**, my jobs, ranked applicants, shortlist / select / reject
- Student: skills, browse + filters, apply, application tracker, skill match %
- Social: thoughts (#hashtags, likes), trending tags, project showcase

## New in v5
**Instagram-style profiles**
- Round profile photo with a gradient ring (green ring + #OpenToWork tag when open to work)
- @username, headline, posts / followers / following counts, Follow button
- Tabs: Projects (or Open jobs), Posts, About (education, skills, languages, contact, links)
- Profile strength bar for the owner

**Profile wizard after signup** (4 steps): photo + @username → about you (city, phone, date of birth,
gender, languages, bio) → education + skills (students) / company details (employers) → links + job preferences.
Also used later as "Edit profile". Photo upload up to 2 MB, real image type checked from the file bytes.

**Follow system + private accounts**
- Public account: follow at once. Private account: follow request → accept / decline
- People page: search by name, @username, skill, city or company; suggestions; requests; followers / following lists
- Private account content is hidden from non-followers in the profile and in the feed
- Employers can still see a private student's profile if that student applied to their job
- Feed has "Everyone" and "Following" views; red badge on People for new requests

**Settings**
- Appearance: Light / Dark / System theme, 6 accent colors, 3 text sizes (live preview)
- Language: Hindi / English for the whole interface (`src/main/resources/i18n/*.properties`)
- Privacy: private account, show email, show phone, appear in search, show like counts
- Job preferences: open to work, preferred job type, city, expected salary (used to rank recommendations)
- Change password, delete account (asks for the password and the word DELETE)

**Security upgrades**
- Passwords: PBKDF2-HMAC-SHA256 with 120,000 rounds (old v4 passwords upgrade automatically at login)
- CSRF protection on every form (secret token per session)
- Security headers (no framing, no MIME sniffing), HttpOnly session cookie, friendly 404/500 page
- All SQL uses PreparedStatement; all user text is escaped on output; links must be http(s)

## Main new files
- `util/Migrator.java` – automatic database upgrade
- `filter/AppFilter.java` – UTF-8, CSRF, security headers, language + theme for every page
- `util/I18n.java` + `resources/i18n/messages_en|hi.properties` – Hindi / English texts
- `dao/FollowDAO.java`, `servlet/PeopleServlet.java` – follow system
- `servlet/WelcomeServlet.java` + `welcome.jsp` – profile wizard
- `servlet/SettingsServlet.java` + `settings.jsp` – settings
- `servlet/ProfileServlet.java` + `profile.jsp` – Instagram-style profile
- `servlet/PhotoServlet.java`, `WEB-INF/tags/avatar.tag` – profile photos
