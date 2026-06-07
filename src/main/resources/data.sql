INSERT INTO rol (id, nombre) VALUES (1, 'ROLE_ADMIN');

INSERT INTO usuario (id, username, password) 
VALUES (1, 'admin', '$2a$10$pyOIo1AYUZX5p44tXqnyn.5r8rGvG1lyW3ISnYKZfOmmShBfJoL2i');

INSERT INTO usuario_roles (usuario_id, rol_id) VALUES (1, 1);