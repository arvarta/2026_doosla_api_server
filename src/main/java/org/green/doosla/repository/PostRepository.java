package org.green.doosla.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.green.doosla.config.DooslaRowMapper;
import org.green.doosla.model.Paging;
import org.green.doosla.model.Post;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class PostRepository {

	private JdbcTemplate jdbcTemplate;
	private DooslaRowMapper dooslaRowMapper;

	public PostRepository(JdbcTemplate jdbcTemplate, DooslaRowMapper dooslaRowMapper) {
		this.jdbcTemplate = jdbcTemplate;
		this.dooslaRowMapper = dooslaRowMapper;
	}

	// 게시글을 작성하되 작성글의 번호를 가져옵니다.
	public Long writePost(Post post) {
		String sql = "INSERT INTO posts(board_no, account_id, title, content, is_fixed, is_cmtable) VALUES (?, ?, ?, ?, ?, ?)";

		KeyHolder keyHolder = new GeneratedKeyHolder();

		jdbcTemplate.update(connection -> {
			PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			ps.setLong(1, post.getBoardNo());
			ps.setString(2, post.getAccountId());
			ps.setString(3, post.getTitle());
			ps.setString(4, post.getContent());
			ps.setBoolean(5, post.isFixed());
			ps.setBoolean(6, post.isCmtable());
			return ps;
		}, keyHolder);

		return (keyHolder.getKey() != null) ? keyHolder.getKey().longValue() : null;
	}

	// 게시글을 수정합니다.
	public int updatePost(String title, String content, boolean isCmtable, Long postNo) {
		String sql = "UPDATE posts SET title = ?, content = ?, is_cmtable = ? WHERE post_no = ?";
		return jdbcTemplate.update(sql, title, content, isCmtable, postNo);
	}

	// 게시글을 삭제합니다.
	public int deletePosts(List<Long> postsNo) {
		int result = 0;
		String sql = "UPDATE posts SET is_deleted = TRUE WHERE post_no = ? AND is_deleted = FALSE";
		for (Long postNo : postsNo) {
			result += jdbcTemplate.update(sql, postNo);
		}
		return result;
	}

	// 삭제된 게시글을 복원합니다.
	public int recoveryPost(List<Long> postsNo) {
		int result = 0;
		String sql = "UPDATE posts SET is_deleted = FALSE WHERE post_no =? AND is_deleted = TRUE";
		for (Long postNo : postsNo) {
			result += jdbcTemplate.update(sql, postNo);
		}
		return result;
	}

	// 게시글을 하드삭제합니다.
	public int hardDeletePost(List<Long> postsNo) {
		int result = 0;
		String sql = "DELETE FROM posts WHERE post_no = ?";
		for (Long postNo : postsNo) {
			result += jdbcTemplate.update(sql, postNo);
		}
		return result;
	}

	// 페이징을 위한 게시글 전체 개수
	public int getPostsListCount(String type, String keyword, Integer categoryNo, boolean isDeleted) {
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT COUNT(*) FROM posts p ");
		sql.append("JOIN accounts a ON p.account_id = a.account_id ");
		sql.append("JOIN employees e ON a.emp_id = e.emp_id ");

		sql.append("JOIN boards b ON p.board_no = b.board_no ");
		sql.append("JOIN categories c ON b.category_no = c.category_no ");
		List<Object> param = new ArrayList<>();

		sql.append("WHERE p.is_deleted = ? ");
		param.add(isDeleted);

		if (categoryNo != null) {
			sql.append("AND c.category_no = ? ");
			param.add(categoryNo);
		}

		if (keyword != null && !keyword.trim().isEmpty()) {
			if ("title".equals(type)) {
				sql.append("AND p.title LIKE ? ");
				param.add("%" + keyword + "%");
			} else if ("content".equals(type)) {
				sql.append("AND p.content LIKE ? ");
				param.add("%" + keyword + "%");
			} else if ("writer".equals(type)) {
				sql.append("AND (a.nick LIKE ? OR e.name LIKE ?) ");
				param.add("%" + keyword + "%");
				param.add("%" + keyword + "%");
			}
		}

		return jdbcTemplate.queryForObject(sql.toString(), Integer.class, param.toArray());
	}

	public List<Map<String, Object>> getPostsList(Paging paging, String type, String keyword, Integer categoryNo,
			boolean isDeleted) {
		StringBuilder sql = new StringBuilder();

		sql.append("SELECT p.*, a.nick, e.name AS emp_name, COUNT(f.file_no) AS file_count, ");
		sql.append("b.board_no, b.name AS board_name, c.category_no, c.name AS category_name ");
		sql.append("FROM posts p ");
		sql.append("JOIN accounts a ON p.account_id = a.account_id ");
		sql.append("JOIN employees e ON a.emp_id = e.emp_id ");
		sql.append("JOIN boards b ON p.board_no = b.board_no ");
		sql.append("JOIN categories c ON b.category_no = c.category_no ");
		sql.append("LEFT JOIN files f ON p.post_no = f.post_no ");

		List<Object> param = new ArrayList<>();

		sql.append("WHERE p.is_deleted = ? ");
		param.add(isDeleted);

		if (categoryNo != null) {
			sql.append("AND c.category_no = ? ");
			param.add(categoryNo);
		}

		if (keyword != null && !keyword.trim().isEmpty()) {
			if ("title".equals(type)) {
				sql.append("AND p.title LIKE ? ");
				param.add("%" + keyword + "%");
			} else if ("content".equals(type)) {
				sql.append("AND p.content LIKE ? ");
				param.add("%" + keyword + "%");
			} else if ("writer".equals(type)) {
				sql.append("AND (a.nick LIKE ? OR e.name LIKE ?) ");
				param.add("%" + keyword + "%");
				param.add("%" + keyword + "%");
			}
		}

		sql.append("GROUP BY p.post_no, a.nick, e.name, b.board_no, b.name, c.category_no, c.name ");

		sql.append("ORDER BY p.post_no DESC LIMIT ? OFFSET ?");
		param.add(paging.getLimit());
		param.add(paging.getOffset());

		return jdbcTemplate.queryForList(sql.toString(), param.toArray());
	}

	// 특정 게시판 게시글 목록 보기
	public List<Map<String, String>> getPostByBoardNo(Integer boardNo, Paging paging) {
		String sql = "SELECT p.*, a.nick,e.name,c.category_no, COUNT(f.file_no) AS file_count " + "FROM posts p "
				+ "JOIN accounts a ON p.account_id = a.account_id " + "JOIN employees e ON a.emp_id = e.emp_id "
				+ "JOIN boards b ON b.board_no = p.board_no " + "JOIN categories c ON c.category_no = b.category_no "
				+ "LEFT JOIN files f ON p.post_no = f.post_no " + "WHERE p.board_no = ? AND p.is_deleted = FALSE "
				+ "GROUP BY p.post_no, a.nick " + "ORDER BY p.is_fixed DESC, p.post_no DESC " + "LIMIT ? OFFSET ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, boardNo, paging.getLimit(), paging.getOffset());
	}

	// 특정 게시판 게시글 수
	public int getCountByBoardNo(Integer boardNo) {
		String sql = "SELECT COUNT(*) FROM posts WHERE board_no = ? AND is_deleted = FALSE";
		return jdbcTemplate.queryForObject(sql, Integer.class, boardNo);
	}

	// 메인보드 대시보드 최근 게시글 5개
	public List<Map<String, String>> recentPostInDashboard(int boardNo) {
		String sql = "SELECT b.name AS board_name,p.*, a.nick,e.name , c.category_no, COUNT(f.file_no) AS file_count "
				+ "FROM posts p JOIN accounts a ON p.account_id = a.account_id "
				+ "JOIN employees e ON e.emp_id = a.emp_id " + "JOIN boards b ON b.board_no = p.board_no "
				+ "JOIN categories c ON c.category_no = b.category_no " + "LEFT JOIN files f ON p.post_no = f.post_no "
				+ "WHERE p.board_no = ? AND p.is_deleted = FALSE " + "GROUP BY p.post_no, a.nick "
				+ "ORDER BY p.post_no DESC LIMIT 5";
		return jdbcTemplate.query(sql, dooslaRowMapper, boardNo);
	}

	public List<Map<String, String>> recentFreeInDashboard() {
		String sql = "SELECT b.name AS board_name,p.*, a.nick,e.name , c.category_no, COUNT(f.file_no) AS file_count "
				+ "FROM posts p JOIN accounts a ON p.account_id = a.account_id "
				+ "JOIN employees e ON e.emp_id = a.emp_id " + "JOIN boards b ON b.board_no = p.board_no "
				+ "JOIN categories c ON c.category_no = b.category_no " + "LEFT JOIN files f ON p.post_no = f.post_no "
				+ "WHERE c.category_no =6 AND p.is_deleted = FALSE " + "GROUP BY p.post_no, a.nick "
				+ "ORDER BY p.post_no DESC LIMIT 5";
		return jdbcTemplate.query(sql, dooslaRowMapper);
	}

	// 통합 게시글 제목 검색
	public List<Map<String, String>> searchPostByTitle(String title, Paging paging) {
		String sql = "SELECT p.*,b.name AS board_name,e.name AS emp_name, a.nick,c.category_no, COUNT(f.file_no) AS file_count "
				+ "FROM posts p JOIN accounts a ON p.account_id = a.account_id "
				+ "JOIN employees e ON a.emp_id = e.emp_id " + "JOIN boards b ON b.board_no = p.board_no "
				+ "JOIN categories c ON c.category_no = b.category_no " + "LEFT JOIN files f ON p.post_no = f.post_no "
				+ "WHERE p.title LIKE ? AND p.is_deleted = FALSE " + "GROUP BY p.post_no, a.nick "
				+ "ORDER BY p.post_no DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, "%" + title + "%", paging.getLimit(), paging.getOffset());
	}

	// 통합 게시글 제목 검색 수
	public int searchCountByByTitle(String title) {
		String sql = "SELECT COUNT(*) FROM posts WHERE title LIKE ? AND is_deleted = FALSE";
		return jdbcTemplate.queryForObject(sql, Integer.class, "%" + title + "%");
	}

	// 통합 게시글 내용 검색
	public List<Map<String, String>> searchPostByContent(String content, Paging paging) {
		String sql = "SELECT p.*, a.nick,b.name AS board_name ,c.category_no, e.name AS emp_name, COUNT(f.file_no) AS file_count "
				+ "FROM posts p JOIN accounts a ON p.account_id = a.account_id "
				+ "JOIN employees e ON a.emp_id = e.emp_id " + "JOIN boards b ON b.board_no = p.board_no "
				+ "JOIN categories c ON c.category_no = b.category_no " + "LEFT JOIN files f ON p.post_no = f.post_no "
				+ "WHERE p.content LIKE ? AND p.is_deleted = FALSE " + "GROUP BY p.post_no, a.nick "
				+ "ORDER BY p.post_no DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, "%" + content + "%", paging.getLimit(), paging.getOffset());
	}

	// 통합 게시글 내용 검색 수
	public int searchCountByContent(String content) {
		String sql = "SELECT COUNT(*) FROM posts WHERE content LIKE ? AND is_deleted = FALSE";
		return jdbcTemplate.queryForObject(sql, Integer.class, "%" + content + "%");
	}

	// 통합 게시글 닉네임 검색
	public List<Map<String, String>> searchPostByNick(String nick, Paging paging) {
		String sql = "SELECT p.*, a.nick,b.name AS board_name,c.category_no, COUNT(f.file_no) AS file_count "
				+ "FROM posts p JOIN accounts a ON p.account_id = a.account_id "
				+ "JOIN boards b ON b.board_no = p.board_no " + "JOIN categories c ON c.category_no = b.category_no "
				+ "LEFT JOIN files f ON p.post_no = f.post_no "
				+ "WHERE a.nick LIKE ? AND c.category_no=6 AND p.is_deleted = FALSE " + "GROUP BY p.post_no, a.nick "
				+ "ORDER BY p.post_no DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, "%" + nick + "%", paging.getLimit(), paging.getOffset());
	}

	// 통합 게시글 닉네임 검색 수
	public int searchCountByNick(String nick) {
		String sql = "SELECT COUNT(*) FROM posts p JOIN accounts a ON p.account_id = a.account_id "
				+ "JOIN boards b ON p.board_no = b.board_no " + "JOIN categories c ON b.category_no = c.category_no "
				+ "WHERE a.nick LIKE ? AND c.category_no=6 AND is_deleted = FALSE";
		return jdbcTemplate.queryForObject(sql, Integer.class, "%" + nick + "%");
	}

	// 통합 게시글 이름으로 검색 카운트
	public int getCountByEmployeeName(String keyword) {
		String sql = "SELECT COUNT(*) " + "FROM posts p " + "JOIN accounts a ON p.account_id = a.account_id "
				+ "JOIN employees e ON a.emp_id = e.emp_id " + "JOIN boards b ON p.board_no = b.board_no "
				+ "JOIN categories c ON b.category_no = c.category_no "
				+ "WHERE e.name LIKE ? AND c.category_no !=6 AND p.is_deleted = 0";

		return jdbcTemplate.queryForObject(sql, Integer.class, "%" + keyword + "%");
	}

	// 통합 게시글 모든 타입 검색 (제목 + 내용 + 작성자)
	public List<Map<String, String>> searchPostAll(String keyword, Paging paging) {
		String sql = "SELECT p.*, a.nick, COUNT(f.file_no) AS file_count "
				+ "FROM posts p JOIN accounts a ON p.account_id = a.account_id "
				+ "LEFT JOIN files f ON p.post_no = f.post_no "
				+ "WHERE (p.title LIKE ? OR p.content LIKE ? OR a.nick LIKE ?) " + "AND p.is_deleted = FALSE "
				+ "GROUP BY p.post_no, a.nick " + "ORDER BY p.post_no DESC LIMIT ? OFFSET ?";
		String searchTag = "%" + keyword + "%";
		return jdbcTemplate.query(sql, dooslaRowMapper, searchTag, searchTag, searchTag, paging.getLimit(),
				paging.getOffset());
	}

	// 통합 게시글 모든 타입 검색 수 (제목 + 내용 + 작성자)
	public int searchCountAll(String keyword) {
		String sql = "SELECT COUNT(*) FROM posts p JOIN accounts a ON p.account_id = a.account_id "
				+ "WHERE (p.title LIKE ? OR p.content LIKE ? OR a.nick LIKE ?) " + "AND p.is_deleted = FALSE ";
		String searchTag = "%" + keyword + "%";
		return jdbcTemplate.queryForObject(sql, Integer.class, searchTag, searchTag, searchTag);
	}

	// 사원 이름으로 게시글 검색 ★
	public List<Map<String, String>> searchPostByEmployeeName(String name, Paging paging) {
		String sql = "SELECT p.*, e.name AS emp_name, b.name AS board_name , a.nick,c.category_no, COUNT(f.file_no) AS file_count "
				+ "FROM posts p JOIN accounts a ON p.account_id = a.account_id "
				+ "JOIN employees e ON a.emp_id = e.emp_id " + "JOIN boards b ON p.board_no = b.board_no "
				+ "JOIN categories c ON c.category_no = b.category_no " + "LEFT JOIN files f ON p.post_no = f.post_no "
				+ "WHERE e.name LIKE ? AND c.category_no != 6 AND p.is_deleted = FALSE "
				+ "GROUP BY p.post_no, a.nick, e.name " + "ORDER BY p.created_at DESC LIMIT ? OFFSET ?";

		return jdbcTemplate.query(sql, dooslaRowMapper, "%" + name + "%", paging.getLimit(), paging.getOffset());
	}

	// 특정 게시판의 게시글 제목 검색
	public List<Map<String, String>> searchPostInBoardByTitle(Integer boardNo, String title, Paging paging) {
		String sql = "SELECT p.*,c.category_no, a.nick,e.name AS emp_name, COUNT(f.file_no) AS file_count "
				+ "FROM posts p JOIN accounts a ON p.account_id = a.account_id "
				+ "JOIN employees e ON a.emp_id = e.emp_id " + "JOIN boards b ON b.board_no = p.board_no "
				+ "JOIN categories c ON c.category_no = b.category_no " + "LEFT JOIN files f ON p.post_no = f.post_no "
				+ "WHERE p.board_no = ? AND p.title LIKE ? AND p.is_deleted = FALSE " + "GROUP BY p.post_no, a.nick "
				+ "ORDER BY p.post_no DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, boardNo, "%" + title + "%", paging.getLimit(),
				paging.getOffset());
	}

	// 특정 게시판의 게시글 제목 검색 수
	public int searchCountInBoardByTitle(Integer boardNo, String title) {
		String sql = "SELECT COUNT(*) FROM posts WHERE board_no = ? AND title LIKE ? AND is_deleted = FALSE";
		return jdbcTemplate.queryForObject(sql, Integer.class, boardNo, "%" + title + "%");
	}

	// 특정 게시판의 게시글 내용 검색
	public List<Map<String, String>> searchPostInBoardByContent(Integer boardNo, String content, Paging paging) {
		String sql = "SELECT p.*, a.nick,e.name AS emp_name, COUNT(f.file_no) AS file_count "
				+ "FROM posts p JOIN accounts a ON p.account_id = a.account_id "
				+ "JOIN employees e ON a.emp_id = e.emp_id " + "LEFT JOIN files f ON p.post_no = f.post_no "
				+ "WHERE p.board_no = ? AND p.content LIKE ? AND p.is_deleted = FALSE " + "GROUP BY p.post_no, a.nick "
				+ "ORDER BY p.post_no DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, boardNo, "%" + content + "%", paging.getLimit(),
				paging.getOffset());
	}

	// 특정 게시판의 게시글 내용 검색 수
	public int searchCountInBoardByContent(Integer boardNo, String content) {
		String sql = "SELECT COUNT(*) FROM posts WHERE board_no = ? AND content LIKE ? AND is_deleted = FALSE";
		return jdbcTemplate.queryForObject(sql, Integer.class, boardNo, "%" + content + "%");
	}

	// 특정 게시판의 게시글 닉네임 검색
	public List<Map<String, String>> searchPostInBoardByNick(Integer boardNo, String nick, Paging paging) {
		String sql = "SELECT p.*, a.nick, COUNT(f.file_no) AS file_count " + "FROM posts p "
				+ "JOIN accounts a ON p.account_id = a.account_id " + "JOIN employees e ON a.emp_id = e.emp_id "
				+ "JOIN boards b ON b.board_no = p.board_no " + "JOIN categories c ON c.category_no = b.category_no "
				+ "LEFT JOIN files f ON p.post_no = f.post_no "
				+ "WHERE p.board_no = ? AND a.nick LIKE ? AND c.category_no = 6 AND p.is_deleted = FALSE "
				+ "GROUP BY p.post_no, a.nick " + "ORDER BY p.post_no DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, boardNo, "%" + nick + "%", paging.getLimit(),
				paging.getOffset());
	}

	// 특정 게시판의 게시글 이름 검색
	public List<Map<String, String>> searchPostInBoardByname(Integer boardNo, String name, Paging paging) {
		String sql = "SELECT p.*, a.nick, e.name AS emp_name, COUNT(f.file_no) AS file_count " + "FROM posts p "
				+ "JOIN accounts a ON p.account_id = a.account_id " + "JOIN boards b ON b.board_no = p.board_no "
				+ "JOIN categories c ON c.category_no = b.category_no " + "JOIN employees e ON a.emp_id = e.emp_id "
				+ "LEFT JOIN files f ON p.post_no = f.post_no "
				+ "WHERE p.board_no = ? AND e.name LIKE ? AND c.category_no != 6 AND p.is_deleted = FALSE "
				+ "GROUP BY p.post_no, a.nick, e.name " + "ORDER BY p.post_no DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, boardNo, "%" + name + "%", paging.getLimit(),
				paging.getOffset());
	}

	// 특정 게시판의 게시글 작성자 검색 수
	public int searchCountInBoardByNick(Integer boardNo, String nick) {
		String sql = "SELECT COUNT(*) FROM posts p JOIN accounts a ON p.account_id = a.account_id "
				+ "WHERE p.board_no = ? AND a.nick LIKE ? AND is_deleted = FALSE";
		return jdbcTemplate.queryForObject(sql, Integer.class, boardNo, "%" + nick + "%");
	}

	// 특정 게시판의 게시글 작성자 검색 수
	public int searchCountInBoardByName(Integer boardNo, String name) {
		String sql = "SELECT COUNT(*) FROM posts p JOIN accounts a ON p.account_id = a.account_id "
				+ "JOIN employees e ON a.emp_id = e.emp_id "
				+ "WHERE p.board_no = ? AND e.name LIKE ? AND is_deleted = FALSE";
		return jdbcTemplate.queryForObject(sql, Integer.class, boardNo, "%" + name + "%");
	}

	// 특정 게시판
	public List<Map<String, String>> searchPostInBoardAll(Integer boardNo, String keyword, Paging paging) {
		String sql = "SELECT p.*, a.nick, c.category_no, e.name AS emp_name, COUNT(f.file_no) AS file_count "
				+ "FROM posts p " + "JOIN accounts a ON p.account_id = a.account_id "
				+ "JOIN boards b ON b.board_no = p.board_no " + "JOIN categories c ON c.category_no = b.category_no "
				+ "JOIN employees e ON a.emp_id = e.emp_id " + "LEFT JOIN files f ON p.post_no = f.post_no "
				+ "WHERE p.board_no = ? AND (p.title LIKE ? OR p.content LIKE ? OR a.nick LIKE ?) AND p.is_deleted = FALSE "
				+ "GROUP BY p.post_no, a.nick, c.category_no, e.name " + "ORDER BY p.post_no DESC LIMIT ? OFFSET ?";
		String searchWord = "%" + keyword + "%";
		return jdbcTemplate.query(sql, dooslaRowMapper, boardNo, searchWord, searchWord, searchWord, paging.getLimit(),
				paging.getOffset());
	}

	// 특정 게시판의 게시글 통합 검색 수
	public int searchCountInBoardAll(Integer boardNo, String keyword) {
		String sql = "SELECT COUNT(*) FROM posts p JOIN accounts a ON p.account_id = a.account_id "
				+ "WHERE p.board_no = ? AND (p.title LIKE ? OR p.content LIKE ? OR a.nick LIKE ?) AND p.is_deleted = FALSE";
		String searchWord = "%" + keyword + "%";
		return jdbcTemplate.queryForObject(sql, Integer.class, boardNo, searchWord, searchWord, searchWord);
	}

	// 게시글 하나만 보기(상세정보)
	public Map<String, String> getPostById(Long postNo, String accountId) {
		String sql = "SELECT p.*, a.nick, e.name, case when r.report_no IS NULL THEN FALSE ELSE TRUE END AS is_reported "
				+ " FROM posts p " + " JOIN accounts a ON p.account_id = a.account_id "
				+ " JOIN employees e ON e.emp_id = a.emp_id "
				+ " LEFT OUTER JOIN reports r ON r.target_type = 'POST' AND r.account_id = ? AND r.target_id = p.post_no"
				+ " WHERE p.post_no = ? ";

		List<Map<String, String>> list = jdbcTemplate.query(sql, dooslaRowMapper, accountId, postNo);
		return list.isEmpty() ? null : list.get(0);
	}

	// 삭제된 게시글 하나만 보기(상세정보)
	public Map<String, String> getPostByDeleted(Long postNo, String accountId) {
		String sql = "SELECT p.*, a.nick, e.name, case when r.report_no IS NULL THEN FALSE ELSE TRUE END AS is_reported "
				+ " FROM posts p " + " JOIN accounts a ON p.account_id = a.account_id "
				+ " JOIN employees e ON a.emp_id = e.emp_id "
				+ " LEFT OUTER JOIN reports r ON r.target_type = 'POST' AND r.account_id = ? AND r.target_id = p.post_no"
				+ " WHERE p.post_no = ? AND p.is_deleted = TRUE";

		List<Map<String, String>> list = jdbcTemplate.query(sql, dooslaRowMapper, accountId, postNo);
		return list.isEmpty() ? null : list.get(0);
	}

	// 게시글을 고정글로 지정
	public int fixPost(Long postNo) {
		String sql = "UPDATE posts SET is_fixed = TRUE WHERE post_no = ?";
		return jdbcTemplate.update(sql, postNo);
	}

	// 고정된 게시글을 해제
	public int unfixPost(Long postNo) {
		String sql = "UPDATE posts SET is_fixed = FALSE WHERE post_no = ?";
		return jdbcTemplate.update(sql, postNo);
	}

	// 특정 사용자가 작성한 게시글 목록 조회 (마이페이지) ★
	public List<Map<String, String>> getPostByAccountId(String accountId, Paging paging) {
		String sql = "SELECT p.*, b.name, COUNT(f.file_no) AS file_count "
				+ "FROM posts p JOIN boards b ON p.board_no = b.board_no "
				+ "LEFT JOIN files f ON p.post_no = f.post_no " + "WHERE p.account_id = ? AND p.is_deleted = FALSE "
				+ "GROUP BY p.post_no, b.name " + "ORDER BY p.post_no DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, accountId, paging.getLimit(), paging.getOffset());
	}

	// 특정 사용자가 작성한 게시글 총 갯수
	public int getCountByAccountId(String accountId) {
		String sql = "SELECT COUNT(*) FROM posts WHERE account_id = ? AND is_deleted = FALSE";
		return jdbcTemplate.queryForObject(sql, Integer.class, accountId);
	}

	// 이미 추천했는지 확인
	public boolean isAlreadyLiked(Long postNo, String accountId) {
		String sql = "SELECT COUNT(*) FROM likes_check WHERE post_no = ? AND account_id = ?";
		Integer count = jdbcTemplate.queryForObject(sql, Integer.class, postNo, accountId);
		return count != null && count > 0;
	}

	// likes +1
	public int addLike(Long postNo) {
		String sql = "UPDATE posts SET likes = likes + 1 WHERE post_no = ?";
		return jdbcTemplate.update(sql, postNo);
	}

	// likes_check 기록
	public int addLikesCheck(Long postNo, String accountId) {
		String sql = "INSERT INTO likes_check (post_no, account_id) VALUES (?, ?)";
		return jdbcTemplate.update(sql, postNo, accountId);
	}

	// 조회수 증가
	public int addViews(Long postNo) {
		String sql = "UPDATE posts SET views = views + 1 WHERE post_no = ?";
		return jdbcTemplate.update(sql, postNo);
	}

	public String getAccountIdByPostNo(Long postNo) {
		String sql = "SELECT account_id FROM posts WHERE post_no = ?";
		try {
			return jdbcTemplate.queryForObject(sql, String.class, postNo);
		} catch (EmptyResultDataAccessException e) {
			return null;
		}
	}

	// likes -1
	public int decreaseLike(Long postNo) {
		String sql = "UPDATE posts SET likes = likes - 1 WHERE post_no = ?";
		return jdbcTemplate.update(sql, postNo);
	}

	// likes_check 삭제
	public int decreaseLikesCheck(Long postNo, String accountId) {
		String sql = "DELETE FROM likes_check WHERE post_no = ? AND account_id = ?";
		return jdbcTemplate.update(sql, postNo, accountId);
	}

	// 내 추천 여부
	public boolean getMyLikes(Long postNo, String accountId) {
		String sql = "SELECT COUNT(*) FROM likes_check WHERE POST_NO = ? AND ACCOUNT_ID = ?";
		Integer count = jdbcTemplate.queryForObject(sql, Integer.class, postNo, accountId);
		return count != null && count > 0;
	}

}