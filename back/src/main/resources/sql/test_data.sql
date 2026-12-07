INSERT INTO users(username, email, password)
VALUES ('user1', 'u1@test.fr', '$2a$10$.Hsa/ZjUVaHqi0tp9xieMeewrnZxrZ5pQRzddUXE/WjDu2ZThe6Iq');
INSERT INTO users(username, email, password)
VALUES ('user2', 'u2@test.fr', '$2a$10$.Hsa/ZjUVaHqi0tp9xieMeewrnZxrZ5pQRzddUXE/WjDu2ZThe6Iq');

INSERT INTO topics(title, description)
VALUES ('Topic 1', 'Description du topic 1');
INSERT INTO topics(title, description)
VALUES ('Topic 2', 'Description du topic 2');

INSERT INTO posts(title, content, topic_id, author_id)
VALUES ('Post 1', 'Description du post 1', 1, 1);
INSERT INTO posts(title, content, topic_id, author_id)
VALUES ('Post 2', 'Description du post 2', 1, 2);
INSERT INTO posts(title, content, topic_id, author_id)
VALUES ('Post 3', 'Description du post 3', 2, 2);

INSERT INTO comments(content, post_id, user_id)
VALUES ('Article très intéressant', 2, 1);