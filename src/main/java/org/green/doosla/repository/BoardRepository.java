package org.green.doosla.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

import org.green.doosla.DooslaApplication;
import org.green.doosla.config.DooslaRowMapper;
import org.green.doosla.model.Board;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class BoardRepository {

	private JdbcTemplate jdbcTemplate;
	private DooslaRowMapper dooslaRowMapper;

	public BoardRepository(JdbcTemplate jdbcTemplate, DooslaRowMapper dooslaRowMapper,
			DooslaApplication dooslaApplication) {
		this.jdbcTemplate = jdbcTemplate;
		this.dooslaRowMapper = dooslaRowMapper;
	}

	// 카테고리가져오기
	public List<Map<String, String>> getAllCategories() {
		String sql = "SELECT * FROM categories ORDER BY category_no ASC";
		return jdbcTemplate.query(sql, dooslaRowMapper);
	}

	// 게시판 삭제
	public int deleteBoard(Integer boardNo) {
		String sql = "DELETE FROM boards WHERE board_no = ?";
		return jdbcTemplate.update(sql, boardNo);
	}

	// 게시판 삭제 되면서 권한 날리기
	public int deleteBoardAccessByBoardNo(Integer boardNo) {
		String sql = "DELETE FROM board_access WHERE board_no = ?";
		return jdbcTemplate.update(sql, boardNo);
	}

	// 게시판 이름 수정
	public int updateBoard(Board board) {
		String sql = "UPDATE boards SET name = ? WHERE board_no = ?";
		return jdbcTemplate.update(sql, board.getName(), board.getBoardNo());
	}

	// 게시판 하나만 가져오기
	public List<Map<String, String>> getBoardByBoardNo(Integer boardNo) {
		String sql = "SELECT b.board_no, b.name AS name, c.name AS category_name, c.category_no " + "FROM boards b "
				+ "JOIN categories c ON b.category_no = c.category_no " + "WHERE b.board_no = ?";

		return jdbcTemplate.query(sql, new DooslaRowMapper(), boardNo);
	}

	// 특정 카테고리에 속한 게시판 리스트 가져오기 (자유게시판 혹은 부서별 게시판 하위)
	// 하위가 없을경우 카테고리가 게시판이 된다
	public List<Map<String, String>> getBoardByCategory(int categoryNo) {
		String sql = "SELECT * FROM boards WHERE category_no = ? ORDER BY board_no ASC";
		return jdbcTemplate.query(sql, dooslaRowMapper, categoryNo);
	}

	// 전체 게시판 리스트(운영자용)
	public List<Map<String, String>> getAllBoards() {
		String sql = "SELECT * FROM boards b";
		return jdbcTemplate.query(sql, dooslaRowMapper);
	}

	// 접근 가능한 게시판 리스트
	public List<Map<String, String>> getAccessBoards(String accountId) {
		String sql = "SELECT b.* FROM boards b JOIN board_access ba ON b.board_no = ba.board_no WHERE ba.account_id = ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, accountId);
	}

	// 권한 주기
	public int giveBoardAccess(Integer boardNo, String accountId) {
		// 이미 권한이 있는지 확인 (checkBoardAccess 메서드 재활용)
		if (checkBoardAccess(boardNo, accountId)) {
			// 이미 권한이 존재하면 INSERT를 수행하지 않고 0(영향받은 행 없음) 반환
			return 0; 
		}
		
		String sql = "INSERT INTO board_access(board_no,account_id) VALUES(?,?)";
		return jdbcTemplate.update(sql, boardNo, accountId);
	}

	// 접근 가능한 게시판 번호 조회
	public List<Integer> getPublicBoardNo() {
		String sql = "SELECT board_no FROM boards b JOIN categories c ON b.category_no = c.category_no"
				+ "	WHERE c.category_no IN(1,2,5,6,7)";
		return jdbcTemplate.queryForList(sql, Integer.class);
	}

	// 권한 조회
	public boolean checkBoardAccess(Integer boardNo, String accountId) {
		String sql = "SELECT COUNT(*) FROM board_access WHERE board_no = ? AND account_id =?";
		int result = jdbcTemplate.queryForObject(sql, Integer.class, boardNo, accountId);
		if (result > 0) {
			return true;
		} else {
			return false;
		}

	}

	// 권한 삭제
	public int deleteBoardAccess(Integer boardNo, String accountId) {
		String sql = "DELETE FROM board_access WHERE board_no = ? AND account_id = ?";
		
		return jdbcTemplate.update(sql, boardNo, accountId); 
	}

	// 해당 유저 접근 권한 게시판 목록 조회
	public List<Map<String, String>> getBoardAccessByAccountId(String accountId) {
		String sql = "SELECT * FROM board_access WHERE account_id =?";
		return jdbcTemplate.query(sql, dooslaRowMapper, accountId);
	}

	public int createBoard(String name, Integer categoryNo) {
		String sql = "INSERT INTO boards (name, category_no) VALUES (?, ?)";

		
		KeyHolder keyHolder = new GeneratedKeyHolder();

		
		jdbcTemplate.update(connection -> {
			// 
			PreparedStatement ps = connection.prepareStatement(sql, new String[] { "board_no" });

			ps.setString(1, name);
			ps.setInt(2, categoryNo);
			return ps;
		}, keyHolder);

		
		return keyHolder.getKey().intValue();
	}

	public void addBoardPermissions(int boardNo, List<String> accountIds) {
		
		String sql = "INSERT INTO board_access(board_no, account_id) VALUES (?, ?)";

		
		jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {

			@Override
			public void setValues(PreparedStatement ps, int i) throws SQLException {
				
				ps.setInt(1, boardNo);

				
				ps.setString(2, accountIds.get(i));
			}

			@Override
			public int getBatchSize() {
				
				return accountIds.size();
			}
		});
	}

	// 공적 게시판 생성
	public Integer createOfficalBoard(String name, Integer categoryNo) {
		String sql = "INSERT INTO boards (name, category_no) VALUES (?, ?)";

		KeyHolder keyHolder = new GeneratedKeyHolder();

		jdbcTemplate.update(new PreparedStatementCreator() {

			@Override
			public PreparedStatement createPreparedStatement(Connection con) throws SQLException {
				PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
				ps.setString(1, name);
				ps.setInt(2, categoryNo);
				return ps;
			}
		}, keyHolder);

		return (keyHolder.getKey() != null) ? keyHolder.getKey().intValue() : null;
	}

	// 이전글 번호 조회 (Long 타입)
	public Long findPrevPostNo(Integer boardNo, Long postNo) {
		String sql = "SELECT post_no FROM posts WHERE board_no = ? AND post_no < ? AND is_deleted = false ORDER BY post_no DESC LIMIT 1";
		try {
			return jdbcTemplate.queryForObject(sql, Long.class, boardNo, postNo);
		} catch (EmptyResultDataAccessException e) {
			return null;
		}
	}

	// 다음글 번호 조회 (Long 타입)
	public Long findNextPostNo(Integer boardNo, Long postNo) {
		String sql = "SELECT post_no FROM posts WHERE board_no = ? AND post_no > ? AND is_deleted = false ORDER BY post_no ASC LIMIT 1";
		try {
			return jdbcTemplate.queryForObject(sql, Long.class, boardNo, postNo);
		} catch (EmptyResultDataAccessException e) {
			return null;
		}
	}

	// 게시글 번호로 게시판 찾기
	public Integer getBoardNoByPostNo(Long postNo) {
		String sql = "SELECT b.board_no FROM boards b JOIN posts p ON p.board_no = b.board_no WHERE post_no = ?";
		return jdbcTemplate.queryForObject(sql, Integer.class, postNo);
	}

	// 카테고리 번호 받기
	public Integer getCategoryNoByPostNo(Long postNo) {
		String sql = "SELECT c.category_no FROM categories c JOIN boards b ON b.category_no = c.category_no "
				+ " JOIN posts p ON p.board_no = b.board_no WHERE post_no =? ";
		return jdbcTemplate.queryForObject(sql, Integer.class, postNo);
	}

	// 게시글 번호로 게시판이름 찾기
	public String getBoardNameByPostNo(Long postNo) {
		String sql = "SELECT b.name FROM boards b JOIN posts p ON p.board_no = b.board_no WHERE post_no = ?";
		return jdbcTemplate.queryForObject(sql, String.class, postNo);
	}

	// 카테고리 이름 받기
	public String getCategoryNameByPostNo(Long postNo) {
		String sql = "SELECT c.name FROM categories c JOIN boards b ON b.category_no = c.category_no"
				+ " JOIN posts p ON p.board_no = b.board_no WHERE post_no =?";
		return jdbcTemplate.queryForObject(sql, String.class, postNo);
	}

	
}