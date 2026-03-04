package org.green.doosla.repository;

import java.util.List;
import java.util.Map;

import org.green.doosla.model.Paging;
import org.green.doosla.model.Report;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ReportRepository {

	private final JdbcTemplate jdbcTemplate;

	public ReportRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	// 신고합니다
	public int doReport(Report report) {
		String sql = "INSERT INTO reports (account_id, target_type, target_id, content) VALUES (?, ?, ?, ?)";
		return jdbcTemplate.update(sql, report.getAccountId(), report.getTargetType(), report.getTargetId(),
				report.getContent());
	}

	// 신고 철회합니다(관리자 권한 신고 삭제하는)
	public int deleteReport(List<Long> reportsNo) {
		int result = 0;
		String sql = "DELETE FROM reports WHERE report_no = ?";
		for (Long reportNo : reportsNo) {
			result += jdbcTemplate.update(sql, reportNo);
			System.out.println("삭제 시도 ID: " + reportNo);
			int affected = jdbcTemplate.update(sql, reportNo);
			System.out.println("삭제 결과: " + affected);
		}
		return result;
	}

	// 신고 확인(is_solve = true를 확인 합니다)
	public int checkSolve(Long reportNo) {
		String sql = "UPDATE reports SET is_solve = true WHERE report_no = ?";
		return jdbcTemplate.update(sql, reportNo);
	}

	// 게시글 신고 베이스 쿼리
	private String getPostReportBase() {
		return """
				SELECT
					p.post_no, p.title, p.content AS post_content,
					p.created_at AS post_date, p.views,
					r.created_at AS report_date,
					e.name AS target_name, a.nick AS target_nick,
					r.content AS report_reason, ct.category_no,b.name AS board_name,
					r.report_no
				FROM reports r
				LEFT JOIN posts p ON p.post_no = r.target_id
				LEFT JOIN boards b ON b.board_no = p.board_no
				LEFT JOIN categories ct ON ct.category_no = b.category_no
				LEFT JOIN accounts a ON p.account_id = a.account_id
				LEFT JOIN employees e ON a.emp_id = e.emp_id
				WHERE r.target_type = 'POST'
				  AND p.is_deleted = false
				""";
	}

	// 댓글 신고 베이스 쿼리
	private String getCommentReportBase() {
		return """
				SELECT
					c.comment_no, c.content AS comment_content, p.post_no, p.title AS post_title,
					r.created_at AS report_date, p.created_at AS post_date,
					e.name AS target_name, a.nick AS target_nick,
					r.content AS report_reason, ct.category_no,b.name AS board_name,
					r.report_no
				FROM reports r
				LEFT JOIN comments c ON c.comment_no = r.target_id
				LEFT JOIN posts p ON c.post_no = p.post_no
				LEFT JOIN boards b ON b.board_no = p.board_no
				LEFT JOIN categories ct ON ct.category_no = b.category_no
				LEFT JOIN accounts a ON c.account_id = a.account_id
				LEFT JOIN employees e ON a.emp_id = e.emp_id
				WHERE r.target_type = 'COMMENT'
				  AND c.is_deleted = false
				""";
	}

	// 유저 신고 베이스 쿼리
	private String getUserReportBase() {
		return """
				SELECT
					a.nick AS target_nick, e.name AS target_name,
					e.emp_id, a.account_id AS target_account_id,
					r.created_at AS report_date, r.content AS report_reason,
					r.report_no
				FROM reports r
				JOIN accounts a ON a.account_id = r.target_id
				JOIN employees e ON a.emp_id = e.emp_id
				WHERE r.target_type = 'USER'
				""";
	}

	// 게시글 신고 카운트 베이스
	private String getPostReportCountBase() {
		return """
				SELECT COUNT(*) FROM reports r
				LEFT JOIN posts p ON p.post_no = r.target_id
				LEFT JOIN accounts a ON p.account_id = a.account_id
				LEFT JOIN employees e ON a.emp_id = e.emp_id
				WHERE r.target_type = 'POST'
				""";
	}

	// 댓글 신고 카운트 베이스
	private String getCommentReportCountBase() {
		return """
				SELECT COUNT(*) FROM reports r
				LEFT JOIN comments c ON c.comment_no = r.target_id
				LEFT JOIN accounts a ON c.account_id = a.account_id
				LEFT JOIN employees e ON a.emp_id = e.emp_id
				WHERE r.target_type = 'COMMENT'
				""";
	}

	// 유저 신고 카운트 베이스
	private String getUserReportCountBase() {
		return """
				SELECT COUNT(*) FROM reports r
				LEFT JOIN accounts a ON r.target_id = a.account_id
				LEFT JOIN employees e ON a.emp_id = e.emp_id
				WHERE r.target_type = 'USER'
				""";
	}

	// [게시글 신고 목록 조회]
	public List<Map<String, Object>> getPostReports(boolean isSolve, Paging paging) {
		String sql = getPostReportBase() + " AND r.is_solve = ? ORDER BY r.created_at DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.queryForList(sql, isSolve, paging.getLimit(), paging.getOffset());
	}

	// [게시글 신고 목록 카운트]
	public int getPostReportsCounts(boolean isSolve) {
		String sql = getPostReportCountBase() + " AND r.is_solve = ?";
		return jdbcTemplate.queryForObject(sql, Integer.class, isSolve);
	}

	// [게시글 닉네임 검색]
	public List<Map<String, Object>> searchPostReportsByNick(String nick, boolean isSolve, Paging paging) {
		String sql = getPostReportBase()
				+ " AND r.is_solve = ? AND a.nick LIKE ? ORDER BY r.created_at DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.queryForList(sql, isSolve, "%" + nick + "%", paging.getLimit(), paging.getOffset());
	}

	// [게시글 닉네임 검색 카운트]
	public int getPostCountsByNick(String nick, boolean isSolve) {
		String sql = getPostReportCountBase() + " AND r.is_solve = ? AND a.nick LIKE ?";
		return jdbcTemplate.queryForObject(sql, Integer.class, isSolve, "%" + nick + "%");
	}

	// [게시글 성명 검색]
	public List<Map<String, Object>> searchPostReportsByName(String name, boolean isSolve, Paging paging) {
		String sql = getPostReportBase()
				+ " AND r.is_solve = ? AND e.name LIKE ? ORDER BY r.created_at DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.queryForList(sql, isSolve, "%" + name + "%", paging.getLimit(), paging.getOffset());
	}

	// [게시글 성명 검색 카운트]
	public int getPostCountsByName(String name, boolean isSolve) {
		String sql = getPostReportCountBase() + " AND r.is_solve = ? AND e.name LIKE ?";
		return jdbcTemplate.queryForObject(sql, Integer.class, isSolve, "%" + name + "%");
	}

	// [게시글 제목 검색]
	public List<Map<String, Object>> searchPostReportsByTitle(String title, boolean isSolve, Paging paging) {
		String sql = getPostReportBase()
				+ " AND r.is_solve = ? AND p.title LIKE ? ORDER BY r.created_at DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.queryForList(sql, isSolve, "%" + title + "%", paging.getLimit(), paging.getOffset());
	}

	// [게시글 제목 검색 카운트]
	public int getPostCountsByTitle(String title, boolean isSolve) {
		String sql = getPostReportCountBase() + " AND r.is_solve = ? AND p.title LIKE ?";
		return jdbcTemplate.queryForObject(sql, Integer.class, isSolve, "%" + title + "%");
	}

	// [게시글 내용 검색]
	public List<Map<String, Object>> searchPostReportsByContent(String content, boolean isSolve, Paging paging) {
		String sql = getPostReportBase()
				+ " AND r.is_solve = ? AND p.content LIKE ? ORDER BY r.created_at DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.queryForList(sql, isSolve, "%" + content + "%", paging.getLimit(), paging.getOffset());
	}

	// [게시글 내용 검색 카운트]
	public int getPostCountsByContent(String content, boolean isSolve) {
		String sql = getPostReportCountBase() + " AND r.is_solve = ? AND p.content LIKE ?";
		return jdbcTemplate.queryForObject(sql, Integer.class, isSolve, "%" + content + "%");
	}

	// [댓글 신고 목록 조회]
	public List<Map<String, Object>> getCommentReports(boolean isSolve, Paging paging) {
		String sql = getCommentReportBase() + " AND r.is_solve = ? ORDER BY r.created_at DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.queryForList(sql, isSolve, paging.getLimit(), paging.getOffset());
	}

	// [댓글 신고 목록 카운트]
	public int getCommentReportsCounts(boolean isSolve) {
		String sql = getCommentReportCountBase() + " AND r.is_solve = ?";
		return jdbcTemplate.queryForObject(sql, Integer.class, isSolve);
	}

	// [댓글 닉네임 검색]
	public List<Map<String, Object>> searchCommentReportsByNick(String nick, boolean isSolve, Paging paging) {
		String sql = getCommentReportBase()
				+ " AND r.is_solve = ? AND a.nick LIKE ? ORDER BY r.created_at DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.queryForList(sql, isSolve, "%" + nick + "%", paging.getLimit(), paging.getOffset());
	}

	// [댓글 닉네임 검색 카운트]
	public int getCommentCountsByNick(String nick, boolean isSolve) {
		String sql = getCommentReportCountBase() + " AND r.is_solve = ? AND a.nick LIKE ?";
		return jdbcTemplate.queryForObject(sql, Integer.class, isSolve, "%" + nick + "%");
	}

	// [댓글 성명 검색]
	public List<Map<String, Object>> searchCommentReportsByName(String name, boolean isSolve, Paging paging) {
		String sql = getCommentReportBase()
				+ " AND r.is_solve = ? AND e.name LIKE ? ORDER BY r.created_at DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.queryForList(sql, isSolve, "%" + name + "%", paging.getLimit(), paging.getOffset());
	}

	// [댓글 성명 검색 카운트]
	public int getCommentCountsByName(String name, boolean isSolve) {
		String sql = getCommentReportCountBase() + " AND r.is_solve = ? AND e.name LIKE ?";
		return jdbcTemplate.queryForObject(sql, Integer.class, isSolve, "%" + name + "%");
	}

	// [댓글 내용 검색]
	public List<Map<String, Object>> searchCommentReportsByContent(String content, boolean isSolve, Paging paging) {
		String sql = getCommentReportBase()
				+ " AND r.is_solve = ? AND c.content LIKE ? ORDER BY r.created_at DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.queryForList(sql, isSolve, "%" + content + "%", paging.getLimit(), paging.getOffset());
	}

	// [댓글 내용 검색 카운트]
	public int getCommentCountsByContent(String content, boolean isSolve) {
		String sql = getCommentReportCountBase() + " AND r.is_solve = ? AND c.content LIKE ?";
		return jdbcTemplate.queryForObject(sql, Integer.class, isSolve, "%" + content + "%");
	}

	// [유저 신고 목록 조회]
	public List<Map<String, Object>> getUserReports(boolean isSolve, Paging paging) {
		String sql = getUserReportBase() + " AND r.is_solve = ? ORDER BY r.created_at DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.queryForList(sql, isSolve, paging.getLimit(), paging.getOffset());
	}

	// [유저 신고 목록 카운트]
	public int getUserReportsCounts(boolean isSolve) {
		String sql = getUserReportCountBase() + " AND r.is_solve = ?";
		return jdbcTemplate.queryForObject(sql, Integer.class, isSolve);
	}

	// [유저 닉네임 검색]
	public List<Map<String, Object>> searchUserReportsByNick(String nick, boolean isSolve, Paging paging) {
		String sql = getUserReportBase()
				+ " AND r.is_solve = ? AND a.nick LIKE ? ORDER BY r.created_at DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.queryForList(sql, isSolve, "%" + nick + "%", paging.getLimit(), paging.getOffset());
	}

	// [유저 닉네임 검색 카운트]
	public int getUserCountsByNick(String nick, boolean isSolve) {
		String sql = getUserReportCountBase() + " AND r.is_solve = ? AND a.nick LIKE ?";
		return jdbcTemplate.queryForObject(sql, Integer.class, isSolve, "%" + nick + "%");
	}

	// [유저 성명 검색]
	public List<Map<String, Object>> searchUserReportsByName(String name, boolean isSolve, Paging paging) {
		String sql = getUserReportBase()
				+ " AND r.is_solve = ? AND e.name LIKE ? ORDER BY r.created_at DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.queryForList(sql, isSolve, "%" + name + "%", paging.getLimit(), paging.getOffset());
	}

	// [유저 성명 검색 카운트]
	public int getUserCountsByName(String name, boolean isSolve) {
		String sql = getUserReportCountBase() + " AND r.is_solve = ? AND e.name LIKE ?";
		return jdbcTemplate.queryForObject(sql, Integer.class, isSolve, "%" + name + "%");
	}
}