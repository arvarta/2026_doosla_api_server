package org.green.doosla.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.green.doosla.config.DooslaRowMapper;
import org.green.doosla.model.Comment;
import org.green.doosla.model.Paging;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CommentRepository {

	private DooslaRowMapper dooslaRowMapper;
	private JdbcTemplate jdbcTemplate;

	public CommentRepository(JdbcTemplate jdbcTemplate, DooslaRowMapper dooslaRowMapper) {
		this.jdbcTemplate = jdbcTemplate;
		this.dooslaRowMapper = dooslaRowMapper;
	}

	// 댓글 작성
	public int addComment(Comment comment) {
		String sql = "INSERT INTO comments(content, post_no, account_id) VALUES (?, ?, ?)";
		return jdbcTemplate.update(sql, comment.getContent(), comment.getPostNo(), comment.getAccountId());
	}

	// 댓글 수정
	public int updateComment(Comment comment) {
		String sql = "UPDATE comments SET content = ? WHERE comment_no = ? AND account_id = ?";
		return jdbcTemplate.update(sql, comment.getContent(), comment.getCommentNo(), comment.getAccountId());
	}

	// 댓글 삭제 (소프트 삭제)
	public int deleteComment(Long commentNo) {
		String sql = "UPDATE comments SET is_deleted = TRUE WHERE comment_no = ?";
		return jdbcTemplate.update(sql, commentNo);
	}

	// 댓글 복원
	public int recoveryComment(Long commentNo) {
		String sql = "UPDATE comments SET is_deleted = FALSE WHERE comment_no = ? AND is_deleted = TRUE";
		return jdbcTemplate.update(sql, commentNo);
	}

	// 댓글 하드삭제
	public int hardDeleteComment(Long commentNo) {
		String sql = "DELETE FROM comments WHERE comment_no = ? AND is_deleted = TRUE";
		return jdbcTemplate.update(sql, commentNo);
	}

	// 댓글 내용 검색
	public List<Map<String, String>> searchCommentByContent(String content, Paging paging) {
		String sql = "SELECT * FROM comments WHERE content LIKE ? AND is_deleted = FALSE ORDER BY comment_no DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, "%" + content + "%", paging.getLimit(), paging.getOffset());
	}

	// 닉네임으로 댓글 검색
	public List<Map<String, String>> searchCommentByNick(String nick, Paging paging) {
		String sql = "SELECT c.* FROM comments c JOIN accounts a ON c.account_id = a.account_id WHERE a.nick = ? AND c.is_deleted = FALSE ORDER BY c.comment_no DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, nick, paging.getLimit(), paging.getOffset());
	}

	// 전체 정렬 조회
	public List<Map<String, String>> sortComment(Paging paging) {
		String sql = "SELECT * FROM comments WHERE is_deleted = FALSE ORDER BY created_at DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, paging.getLimit(), paging.getOffset());
	}

	// 답글 작성
	public int addReply(Comment comment) {
		String sql = "INSERT INTO comments(content, post_no, reply_no, account_id) VALUES(?, ?, ?, ?)";
		return jdbcTemplate.update(sql, comment.getContent(), comment.getPostNo(), comment.getReplyNo(),
				comment.getAccountId());
	}

	// 특정 사용자 댓글 조회 (Join 테이블 post_no 일치)
	public List<Map<String, String>> getCommentByAccountId(String accountId, Paging paging) {
		String sql = "SELECT c.*, p.title,b.* FROM comments c JOIN posts p ON c.post_no = p.post_no JOIN boards b ON b.board_no = p.board_no "
				+ "WHERE c.account_id = ? ORDER BY c.created_at DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, accountId, paging.getLimit(), paging.getOffset());
	}

// 특정 사용자 댓글 조회 총 갯수
	public int getCountByAccountId(String accountId) {
		String sql = "SELECT COUNT(*) FROM comments WHERE account_id = ?";
		return jdbcTemplate.queryForObject(sql, Integer.class, accountId);
	}

// 특정 게시글의 댓글 조회
	public List<Map<String, String>> getCommentByPostNo(Long postNo, String accountId) {
		String sql = "SELECT c.*, a.nick ,e.name, case when r.report_no IS NULL THEN FALSE ELSE TRUE END AS is_reported"
				+ " FROM comments c JOIN accounts a ON c.account_id = a.account_id "
				+ " JOIN employees e ON a.emp_id = e.emp_id "
				+ " LEFT OUTER JOIN reports r ON r.target_type = 'COMMENT' AND r.account_id = ? AND r.target_id = c.comment_no "
				+ " WHERE c.post_no = ? AND c.reply_no is NULL ";
		return jdbcTemplate.query(sql, dooslaRowMapper, accountId, postNo);
		
	}

	// 특정 게시글의 답글 조회
	public List<Map<String, String>> getReplyByPostNo(Long postNo, String accountId) {
		String sql = "SELECT c.*, a.nick , e.name, case when r.report_no IS NULL THEN FALSE ELSE TRUE END AS is_reported"
				+ " FROM comments c JOIN accounts a ON c.account_id = a.account_id "
				+ " JOIN employees e ON a.emp_id = e.emp_id"
				+ " LEFT OUTER JOIN reports r ON r.target_type = 'COMMENT' AND r.account_id = ? AND r.target_id = c.comment_no "
				+ " WHERE c.post_no = ? AND c.reply_no is not NULL ";
		return jdbcTemplate.query(sql, dooslaRowMapper, accountId, postNo);
	}

	public List<Map<String, String>> getCommentList(boolean isDeleted, String keyword, String searchType,
			Paging paging) {
		StringBuilder sql = new StringBuilder(
				"SELECT e.name AS emp_name , a.nick,c.comment_no, c.content,ct.category_no ,c.created_at, b.name AS board_name,"
						+ " p.title, reply_no , p.post_no, b.board_no FROM comments c");
		sql.append(" JOIN posts p ON c.post_no = p.post_no");
		sql.append(" JOIN boards b ON p.board_no = b.board_no");
		sql.append(" JOIN categories ct ON ct.category_no = b.category_no");
		sql.append(" JOIN accounts a ON c.account_id = a.account_id");
		sql.append(" JOIN employees e ON e.emp_id = a.emp_id");

		List<Object> param = new ArrayList<>();

		if (isDeleted == false) {
			sql.append(" WHERE c.is_deleted = FALSE");
		} else {
			sql.append(" WHERE c.is_deleted = TRUE");
		}

		if (keyword != null && !keyword.trim().isEmpty() && searchType != null) {
			if ("nick".equals(searchType)) {
				sql.append(" AND a.nick LIKE ?");
				param.add("%" + keyword + "%");
			} else if ("name".equals(searchType)) {
				sql.append(" AND e.name LIKE ?");
				param.add("%" + keyword + "%");
			} else if ("content".equals(searchType)) {
				sql.append(" AND c.content LIKE ?");
				param.add("%" + keyword + "%");
			}
		}
		sql.append(" LIMIT ? OFFSET ?");
		param.add(paging.getLimit());
		param.add(paging.getOffset());

		return jdbcTemplate.query(sql.toString(), dooslaRowMapper, param.toArray());
	}

	public int getCommentListCount(boolean isDeleted, String keyword, String searchType) {
		StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM comments c");
		sql.append(" JOIN posts p ON c.post_no = p.post_no");
		sql.append(" JOIN accounts a ON c.account_id = a.account_id");
		sql.append(" JOIN employees e ON e.emp_id = a.emp_id");

		List<Object> param = new ArrayList<>();

		if (isDeleted == false) {
			sql.append(" WHERE c.is_deleted = FALSE");
		} else {
			sql.append(" WHERE c.is_deleted = TRUE");
		}

		if (keyword != null && !keyword.trim().isEmpty() && searchType != null) {
			if ("nick".equals(searchType)) {
				sql.append(" AND a.nick LIKE ?");
				param.add("%" + keyword + "%");
			} else if ("name".equals(searchType)) {
				sql.append(" AND e.name LIKE ?");
				param.add("%" + keyword + "%");
			} else if ("content".equals(searchType)) {
				sql.append(" AND c.content LIKE ?");
				param.add("%" + keyword + "%");
			}
		}

		return jdbcTemplate.queryForObject(sql.toString(), Integer.class, param.toArray());
	}

	public String getAccountIdByCommentNo(Long commentNo) {
		String sql = "SELECT account_id FROM comments WHERE comment_no = ?";

		try {
			// queryForObject는 결과가 없을 경우 EmptyResultDataAccessException이 발생하므로 예외처리를 해주면
			// 안전합니다.
			return jdbcTemplate.queryForObject(sql, String.class, commentNo);
		} catch (EmptyResultDataAccessException e) {
			// 해당 번호의 댓글이 없는 경우 null 반환
			return null;
		}
	}

}