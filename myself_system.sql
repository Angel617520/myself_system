CREATE DATABASE IF NOT EXISTS myself_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE myself_system;

DROP TABLE IF EXISTS task_item;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(100) NOT NULL,
    nickname VARCHAR(50) NOT NULL,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE task_item (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    describtion VARCHAR(255) DEFAULT NULL,
    state INT NOT NULL DEFAULT 0,
    priority INT NOT NULL DEFAULT 1,
    deadline DATETIME DEFAULT NULL,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    PRIMARY KEY (id),
    KEY idx_task_user_id (user_id),
    CONSTRAINT fk_task_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO users (username, password, nickname, create_time, update_time)
VALUES
('admin', '123456', 'Administrator', NOW(), NOW()),
('student1', '123456', 'Student One', NOW(), NOW());

INSERT INTO task_item (user_id, title, describtion, state, priority, deadline, create_time, update_time)
VALUES
(1, 'Learn Spring Boot', 'Finish controller and service layer practice', 0, 2, '2026-06-30 18:00:00', NOW(), NOW()),
(1, 'Review MyBatis', 'Practice mapper xml and dynamic sql', 1, 1, '2026-06-28 20:00:00', NOW(), NOW()),
(2, 'Build Vue page', 'Complete login and task list page', 0, 2, '2026-07-02 21:00:00', NOW(), NOW());
