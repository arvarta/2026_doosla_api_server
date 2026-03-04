dooslaboardsCREATE DATABASE doosla
USE doosla;

CREATE TABLE accounts (
  account_id varchar(20) COLLATE utf8mb4_0900_bin NOT NULL PRIMARY KEY,
  emp_id varchar(30) NOT NULL,
  pw char(255) NOT NULL,
  nick char(10) NOT NULL,
  is_access tinyint(1) NOT NULL DEFAULT '0',
  is_admin tinyint(1) NOT NULL DEFAULT '0',
  is_banned tinyint(1) NOT NULL DEFAULT '0',
  ban_date timestamp NULL DEFAULT NULL
);

CREATE TABLE boards (
  board_no INT PRIMARY KEY NOT NULL AUTO_INCREMENT,
  name char(255) NOT NULL,
  category_no tinyint NOT NULL
);

CREATE TABLE board_access (
  account_id varchar(20) NOT NULL,
  board_no int NOT NULL,
  PRIMARY KEY (account_id,board_no)
);

CREATE TABLE categories (
  category_no TINYINT PRIMARY KEY NOT NULL AUTO_INCREMENT,
  name varchar(20) NOT NULL
);

CREATE TABLE comments (
  comment_no bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
  post_no bigint NOT NULL,
  reply_no bigint DEFAULT NULL,
  account_id varchar(20) NOT NULL,
  content text NOT NULL,
  created_at timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  is_deleted tinyint(1) NOT NULL DEFAULT '0'
);

CREATE TABLE employees (
  emp_id varchar(30) PRIMARY KEY NOT NULL,
  name varchar(30) NOT NULL,
  tel varchar(30) NOT NULL,
  birth date NOT NULL,
  email varchar(50) NOT NULL,
  addr varchar(50) NOT NULL,
  `rank` varchar(30) NOT NULL,
  hire_date date NOT NULL,
  department varchar(30) NOT NULL
);

CREATE TABLE files (
  file_no BIGINT PRIMARY KEY NOT NULL AUTO_INCREMENT,
  name varchar(255) NOT NULL,
  real_name varchar(255) NOT NULL,
  created_at timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  post_no bigint DEFAULT NULL,
  qna_no bigint DEFAULT NULL,
  is_a_file tinyint(1) NOT NULL DEFAULT '0'
);

CREATE TABLE likes_check (
  post_no BIGINT NOT NULL,
  account_id varchar(20) NOT NULL,
  PRIMARY KEY (post_no, account_id)
);

CREATE TABLE notifications (
  noti_no bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
  recipient_id varchar(20) NOT NULL,
  noti_type varchar(20) NOT NULL,
  target_no bigint NOT NULL,
  created_at timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  content TEXT NOT NULL
);

CREATE TABLE posts (
  post_no bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
  board_no int NOT NULL,
  account_id varchar(20) NOT NULL,
  title varchar(100) NOT NULL,
  content text NOT NULL,
  created_at timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  views int NOT NULL DEFAULT '0',
  likes int NOT NULL DEFAULT '0',
  is_fixed tinyint(1) NOT NULL DEFAULT '0',
  is_deleted tinyint(1) NOT NULL DEFAULT '0',
  is_cmtable tinyint(1) NOT NULL DEFAULT '1'
);

CREATE TABLE qna_posts (
  qna_no bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
  board_no int NOT NULL DEFAULT '5',
  account_id varchar(20) NOT NULL,
  type_title varchar(30) NOT NULL,
  q_content text NOT NULL,
  is_answered tinyint(1) NOT NULL DEFAULT '0',
  a_content text,
  q_date timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  a_date timestamp NULL DEFAULT NULL,
  is_deleted tinyint(1) NOT NULL DEFAULT (0)
);

CREATE TABLE qna_types (
  type_title varchar(30) PRIMARY KEY NOT NULL
);

CREATE TABLE reports (
  report_no bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
  account_id varchar(20) NOT NULL,
  target_type varchar(30) NOT NULL,
  target_id varchar(30) NOT NULL,
  created_at timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  content text NOT NULL,
  is_solve tinyint(1) NOT NULL DEFAULT '0'
);

INSERT INTO accounts (account_id, emp_id, pw, nick, is_access, is_admin, is_banned, ban_date) VALUES
	('admin', '24-00000001', '$2a$10$Z8ZxQG1/iL1ZkVYOeYC4duGmhdH8cj9kll.rM.5BdlYWMK.N1Xtqe', '관리자', 1, 1, 0, NULL);

INSERT INTO boards (board_no, name, category_no) VALUES
	(1, '공지 게시판', 1),
	(2, '자료 게시판', 2),
	(5, '문의 게시판', 5),
	(6, '자유 게시판', 6),
	(7, '오늘의 식단', 7);

INSERT INTO board_access (account_id, board_no) VALUES
	('admin', 1),
	('admin', 2),
	('admin', 5),
	('admin', 6),
	('admin', 7);

INSERT INTO categories (category_no, name) VALUES
	(1, '공지 게시판'),
	(2, '자료 게시판'),
	(3, '부서별 게시판'),
	(4, '프로젝트 게시판'),
	(5, '문의 게시판'),
	(6, '자유 게시판'),
	(7, '오늘의 식단');

INSERT INTO employees (emp_id, name, tel, birth, email, addr, `rank`, hire_date, department) VALUES
	('24-00000001', '관리자', '010-0000-0000', '1985-01-01', 'stn1005080@gmail.com', '서울', '부장', '2024-01-01', '운영팀'),
	('24-00000002', '박수미', '010-1111-2222', '1992-03-10', 'brown2314@naver.com', '경기', '대리', '2024-02-01', '개발팀'),
	('24-00000003', '이준성', '010-2222-3333', '1994-05-20', 'dlwd9789@naver.com', '인천', '사원', '2024-02-15', '개발팀'),
	('24-00000004', '김동건', '010-3333-4444', '1988-07-15', 'gimd5043@gmail.com', '서울', '과장', '2024-01-10', '기획팀'),
	('24-00000005', '김동언', '010-8089-6911', '1994-02-15', 'wcloving3c@gmail.com', '부산', '사원', '2024-04-12', '개발팀'),
	('24-00000006', '김성재', '010-4444-5555', '1982-01-11', 'stn1005080@gmail.com', '부산', '사원', '2026-02-24', '운영팀'),
	('24-00000007', '추성빈', '010-8820-9083', '1997-01-23', 'sxxxxxb@naver.com', '서울', '사원', '2026-02-25', '기획팀'),
	('24-00000008', '류다빈', '010-8888-8888', '1993-03-03', 'ryudabin@nate.com', '대전', '사원', '2020-01-01', '운영팀'),
	('24-00000009', '윤종두', '010-5555-6666', '1995-08-12', 'arvarta@nate.com', '대구', '사원', '2026-02-25', '개발팀'),
	('24-00000010', '오준곤', '010-9999-0000', '1989-11-20', 'temp@mail.com', '광주', '대리', '2026-02-25', '기획팀');

INSERT INTO qna_types (type_title) VALUES
	('건의사항'),
	('복지문의'),
	('시스템오류'),
	('인사행정');
	
	
SELECT n.*,b.*,c.created_at AS c_created_at FROM notifications n 
LEFT JOIN comments c ON n.target_no = c.comment_no 
LEFT JOIN boards b ON n.noti_no = b.board_no 
JOIN posts p ON c.comment_no = p.post_no

WHERE recipient_id = 'admin' ORDER BY created_at DESC;