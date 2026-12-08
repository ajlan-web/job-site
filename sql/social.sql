-- Social layer: Thoughts, Likes, Project Showcase, Bio.  Run ONCE:  mysql -u root < sql/social.sql
USE jobsite;

CREATE TABLE IF NOT EXISTS projects (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  title VARCHAR(100) NOT NULL,
  description VARCHAR(600) NOT NULL,
  tech_tags VARCHAR(300),              -- comma separated, picked from the skill list
  link VARCHAR(300),                   -- GitHub / live demo (http or https)
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS thoughts (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  content VARCHAR(600) NOT NULL,       -- max 280 characters, checked in Java
  tags VARCHAR(300) NOT NULL DEFAULT '',  -- hashtags stored as ",java,sql," for easy search
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS likes (
  thought_id INT NOT NULL,
  user_id INT NOT NULL,
  PRIMARY KEY (thought_id, user_id),   -- one like per person per thought
  FOREIGN KEY (thought_id) REFERENCES thoughts(id) ON DELETE CASCADE,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- keep this line LAST (it fails with "Duplicate column" if you run the file twice, which is harmless)
ALTER TABLE users ADD COLUMN bio VARCHAR(300) NULL;
