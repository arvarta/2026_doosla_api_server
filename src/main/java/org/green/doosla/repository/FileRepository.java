package org.green.doosla.repository;

import java.util.List;
import java.util.Map;

import org.green.doosla.config.DooslaRowMapper;
import org.green.doosla.model.FileDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class FileRepository {

	private JdbcTemplate jdbcTemplate;
	private DooslaRowMapper dooslaRowMapper;

	public FileRepository(JdbcTemplate jdbcTemplate, DooslaRowMapper dooslaRowMapper) {
		this.jdbcTemplate = jdbcTemplate;
		this.dooslaRowMapper = dooslaRowMapper;
	}

	// 일반 게시글 파일 첨부
	public int fileInput(FileDto file) {
		String sql = "INSERT INTO files(name,real_name,created_at,post_no) VALUES (?,?,?,?)";
		return jdbcTemplate.update(sql, file.getName(), file.getRealName(), file.getCreatedAt(), file.getPostNo());

	}

	// 파일 첨부 문의글을 위하ㅣ여
	public int fileInputToQna(FileDto file) {
		String sql = "INSERT INTO files(name,real_name,created_at,qna_no) VALUES (?,?,?,?)";
		return jdbcTemplate.update(sql, file.getName(), file.getRealName(), file.getCreatedAt(), file.getQnaNo());

	}

	// 파일 첨부 문의답변을 위하ㅣ여
	public int fileInputToAnswer(FileDto file) {
		String sql = "INSERT INTO files(name,real_name,created_at,qna_no, is_a_file) VALUES (?,?,?,?,?)";
		return jdbcTemplate.update(sql, file.getName(), file.getRealName(), file.getCreatedAt(), file.getQnaNo(), true);
	}

	// 파일 삭제
	public int fileDelete(Long fileNo) {
		String sql = "DELETE FROM files WHERE file_no = ?";
		return jdbcTemplate.update(sql, fileNo);
	}

	// 파일 조회
	public List<Map<String, String>> getFiles(Long postNo) {
		String sql = "SELECT * FROM files WHERE post_no =?";
		return jdbcTemplate.query(sql, dooslaRowMapper, postNo);
	}

	// 파일 조회
	public List<Map<String, String>> getFilesForQna(Long qnaNo) {
		String sql = "SELECT * FROM files WHERE qna_no =?";
		return jdbcTemplate.query(sql, dooslaRowMapper, qnaNo);
	}

	// 파일 아디로 파일 조회
	public Map<String, String> getFileByFileNo(Long fileNo) {
		String sql = "SELECT * FROM files WHERE file_no = ?";
		List<Map<String, String>> result = jdbcTemplate.query(sql, dooslaRowMapper, fileNo);
		return result.isEmpty() ? null : result.get(0);
	}

	// 마지막에 생성 된 게시글번호을 가져옵니다
	public Long getRecentPostNo() {
		String sql = "SELECT LAST_INSERT_ID()";
		return jdbcTemplate.queryForObject(sql, Long.class);

	}
}
