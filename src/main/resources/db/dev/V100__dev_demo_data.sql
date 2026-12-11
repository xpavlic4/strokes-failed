-- Demo data for local development only (dev profile). Never loaded in production.
-- Logins: admin / admin (ADMIN), player / player (PLAYER)
INSERT INTO players (id, name, username, password_hash, handicap, hcp_level, role) VALUES
  (1, 'Admin', 'admin', '{bcrypt}$2a$10$ePC8XrHuhrTQ8ysgh490Uej8yaVsieLxEJ/VdDZBrFsIhKdE1VxiG', 8.2, 'LOW', 'ADMIN'),
  (2, 'Demo Player', 'player', '{bcrypt}$2a$10$vDoqdyI2p21fdRpu62j5GeFCAcEGhUC5.0qy16IhsQ8y4erPLv27C', 18.4, 'MID', 'PLAYER');
ALTER TABLE players ALTER COLUMN id RESTART WITH 100;

INSERT INTO courses (id, name, location, created_by) VALUES (1, 'Demo Golf Club', 'Vienna, Austria', 1);
ALTER TABLE courses ALTER COLUMN id RESTART WITH 100;

INSERT INTO tees (course_id, name, rating, slope) VALUES
  (1, 'Yellow', 71.2, 129),
  (1, 'Red', 72.8, 126);

INSERT INTO holes (course_id, number, par, length_m, stroke_index) VALUES
  (1, 1, 4, 365, 7),
  (1, 2, 5, 480, 11),
  (1, 3, 3, 155, 17),
  (1, 4, 4, 390, 1),
  (1, 5, 4, 340, 13),
  (1, 6, 4, 410, 3),
  (1, 7, 3, 175, 15),
  (1, 8, 5, 505, 9),
  (1, 9, 4, 380, 5),
  (1, 10, 4, 360, 8),
  (1, 11, 4, 395, 2),
  (1, 12, 3, 140, 18),
  (1, 13, 5, 470, 10),
  (1, 14, 4, 330, 14),
  (1, 15, 4, 415, 4),
  (1, 16, 3, 185, 16),
  (1, 17, 5, 520, 12),
  (1, 18, 4, 400, 6);

INSERT INTO hole_hazards (hole_id, shot_type, hazard, side)
  SELECT id, 'TEE', 'OOB', 'LEFT' FROM holes WHERE course_id = 1 AND number = 1;
INSERT INTO hole_hazards (hole_id, shot_type, hazard, side)
  SELECT id, 'APPROACH', 'WATER', 'RIGHT' FROM holes WHERE course_id = 1 AND number = 1;
INSERT INTO hole_hazards (hole_id, shot_type, hazard, side)
  SELECT id, 'TEE', 'WATER', 'SHORT' FROM holes WHERE course_id = 1 AND number = 3;
INSERT INTO hole_hazards (hole_id, shot_type, hazard, side)
  SELECT id, 'GREEN', 'BUNKER', 'LONG' FROM holes WHERE course_id = 1 AND number = 3;
