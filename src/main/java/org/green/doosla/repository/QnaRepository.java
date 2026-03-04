package org.green.doosla.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.green.doosla.config.DooslaRowMapper;
import org.green.doosla.model.Paging;
import org.green.doosla.model.QnaPost;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class QnaRepository {

	private final DooslaRowMapper dooslaRowMapper;
	private final JdbcTemplate jdbcTemplate;

	public QnaRepository(JdbcTemplate jdbcTemplate, DooslaRowMapper dooslaRowMapper) {
		this.dooslaRowMapper = dooslaRowMapper;
		this.jdbcTemplate = jdbcTemplate;
	}

	// 문의 유형 추가
	public int addType(String typeTitle) {
		String sql = "INSERT INTO qna_types(type_title) VALUES (?)";
		return jdbcTemplate.update(sql, typeTitle);
	}

	// 유형 제목 수정
	public int updateTypeTitle(String oldTitle, String newTitle) {
		String sql = "UPDATE qna_types SET type_title = ? WHERE type_title = ?";
		return jdbcTemplate.update(sql, newTitle, oldTitle);
	}

	// 문의 유형 삭제
	public int deleteType(String typeTitle) {
		String sql = "DELETE FROM qna_types WHERE type_title = ?";
		return jdbcTemplate.update(sql, typeTitle);
	}

	// 문의 유형 상세 조회
	public List<Map<String, String>> lookupType(String typeTitle) {
		String sql = "SELECT * FROM qna_types WHERE type_title = ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, typeTitle);
	}

	// 문의 유형 전체 조회
	public List<Map<String, String>> getAllTypes() {
		String sql = "SELECT * FROM qna_types";
		return jdbcTemplate.query(sql, dooslaRowMapper);
	}

	public Long writeQuestionPost(QnaPost qnaPost) {
		String sql = "INSERT INTO qna_posts(account_id, type_title, q_content) VALUES (?, ?, ?)";
		KeyHolder keyHolder = new GeneratedKeyHolder();
		jdbcTemplate.update(connection -> {
			PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			ps.setString(1, qnaPost.getAccountId());
			ps.setString(2, qnaPost.getTypeTitle());
			ps.setString(3, qnaPost.getQContent());
			return ps;
		}, keyHolder);
		return (keyHolder.getKey() != null) ? keyHolder.getKey().longValue() : null;
	}

	// 특정 사용자의 문의 목록 조회
	public List<Map<String, String>> getQuestionListByAccountId(String accountId, Paging paging) {
		String sql = "SELECT q.*, COUNT(f.file_no) AS file_count ,e.name" + " FROM qna_posts q "
				+ "JOIN accounts a ON q.account_id = a.account_id " + "JOIN employees e ON a.emp_id = e.emp_id "
				+ "LEFT JOIN files f ON q.qna_no = f.qna_no " + "WHERE q.account_id = ? AND q.is_deleted = FALSE "
				+ "GROUP BY q.qna_no,e.name " + "ORDER BY q.qna_no DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, accountId, paging.getLimit(), paging.getOffset());
	}

	// 특정 사용자의 문의 목록 총 갯수
	public int getCountByAccountId(String accountId) {
		String sql = "SELECT COUNT(*) FROM qna_posts WHERE account_id = ? AND is_deleted = FALSE";
		return jdbcTemplate.queryForObject(sql, Integer.class, accountId);
	}

	// 상세 조회
	public Map<String, String> getQnaPostDetail(Long qnaNo) {
		String sql = "SELECT q.*,e.name FROM qna_posts q" + " JOIN accounts a ON q.account_id = a.account_id"
				+ " JOIN employees e ON a.emp_id = e.emp_id" + " WHERE qna_no = ? AND is_deleted = false";
		List<Map<String, String>> list = jdbcTemplate.query(sql, dooslaRowMapper, qnaNo);
		return list.isEmpty() ? null : list.get(0);
	}

	// 문의 글 리스트 조회 (파일 카운트 추가)
	public List<Map<String, String>> getQnaList(Paging paging, boolean isAnswered, String typeTitle, String keyword,
			String searchType) {
		StringBuilder sql = new StringBuilder("SELECT q.*, e.name, COUNT(f.file_no) AS file_count FROM qna_posts q");
		sql.append(" JOIN qna_types qt ON q.type_title = qt.type_title");
		sql.append(" JOIN accounts a ON q.account_id = a.account_id");
		sql.append(" JOIN employees e ON a.emp_id = e.emp_id");
		sql.append(" LEFT JOIN files f ON q.qna_no = f.qna_no");
		sql.append(" WHERE q.is_deleted = false");

		List<Object> param = new ArrayList<>();
		if (!isAnswered) {
			sql.append(" AND q.is_answered = FALSE");
		} else {
			sql.append(" AND q.is_answered = TRUE");
		}
		if (typeTitle != null && !typeTitle.isEmpty()) {
			sql.append(" AND qt.type_title = ?");
			param.add(typeTitle);
		}
		if (keyword != null && !keyword.isEmpty()) {
			if ("content".equals(searchType)) {
				sql.append(" AND q.q_content LIKE ?");
				param.add("%" + keyword + "%");
			} else if ("name".equals(searchType)) {
				sql.append(" AND e.name LIKE ?");
				param.add("%" + keyword + "%");
			}
		}

		sql.append(" GROUP BY q.qna_no, e.name");

		sql.append(" ORDER BY q.is_answered = true ASC, q.q_date DESC");

		sql.append(" LIMIT ? OFFSET ?");
		param.add(paging.getLimit());
		param.add(paging.getOffset());

		return jdbcTemplate.query(sql.toString(), dooslaRowMapper, param.toArray());
	}

	// 문의글 카운트세기
	public int getQnaListCount(boolean isAnswered, String typeTitle, String keyword, String searchType) {
		StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM qna_posts q");
		sql.append(" JOIN qna_types qt ON q.type_title = qt.type_title");
		sql.append(" JOIN accounts a ON q.account_id = a.account_id");
		sql.append(" JOIN employees e ON a.emp_id = e.emp_id");
		sql.append(" WHERE q.is_deleted = false");

		List<Object> param = new ArrayList<>();
		if (!isAnswered) {
			sql.append(" AND q.is_answered = FALSE");
		} else {
			sql.append(" AND q.is_answered = TRUE");
		}
		if (typeTitle != null && !typeTitle.isEmpty()) {
			sql.append(" AND qt.type_title = ?");
			param.add(typeTitle);
		}
		if (keyword != null && !keyword.isEmpty()) {
			if ("content".equals(searchType)) {
				sql.append(" AND q.q_content LIKE ?");
				param.add("%" + keyword + "%");
			} else if ("name".equals(searchType)) {
				sql.append(" AND e.name LIKE ?");
				param.add("%" + keyword + "%");
			}
		}

		return jdbcTemplate.queryForObject(sql.toString(), Integer.class, param.toArray());
	}

	// 관리자 답변
	public int writeAnswerPost(QnaPost qnaPost) {
		String sql = "UPDATE qna_posts SET is_answered = TRUE , a_content = ?, a_date = NOW() WHERE qna_no = ?";
		return jdbcTemplate.update(sql, qnaPost.getAContent(), qnaPost.getQnaNo());
	}

	public String getQnaIdByNo(Long qnaNo) {
		String sql = "SELECT account_id FROM qna_posts WHERE qna_no = ?";

		return jdbcTemplate.queryForObject(sql, String.class, qnaNo);
	}

	// 문의글 수정
	public int updateQuestionPost(QnaPost qnaPost) {
		String sql = "UPDATE qna_posts SET type_title = ?, q_content = ? WHERE qna_no = ? AND is_answered = FALSE";
		return jdbcTemplate.update(sql, qnaPost.getTypeTitle(), qnaPost.getQContent(), qnaPost.getQnaNo());
	}

	// 답변글 수정
	public int updateAnswerPost(QnaPost qnaPost) {
		String sql = "UPDATE qna_posts SET a_content = ? WHERE qna_no = ?";
		return jdbcTemplate.update(sql, qnaPost.getAContent(), qnaPost.getQnaNo());
	}
}