package org.green.doosla.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.green.doosla.config.DooslaRowMapper;
import org.green.doosla.model.Account;
import org.green.doosla.model.Employee;
import org.green.doosla.model.Paging;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AccountRepository {

	private JdbcTemplate jdbcTemplate;
	private DooslaRowMapper dooslaRowMapper;

	public AccountRepository(JdbcTemplate jdbcTemplate, DooslaRowMapper dooslaRowMapper) {
		this.jdbcTemplate = jdbcTemplate;
		this.dooslaRowMapper = dooslaRowMapper;
	}

	// 사용자가 최초의 사내게시판 가입 승인 요청 시, 레코드를 생성한다.
	public int requestAccount(Account account) {
		String sql = "INSERT INTO accounts (account_id, emp_id, pw, nick) VALUES (?, ?, ?, ?)";
		return jdbcTemplate.update(sql, account.getAccountId(), account.getEmpId(), account.getPw(), account.getNick());
	}

	// 사번으로 임직원을 검색한다.(실존 사번인지 확인용)
	public Map<String, String> getEmployeeByEmpId(String empId) {
		String sql = "SELECT * FROM employees WHERE emp_id = ?";
		List<Map<String, String>> result = jdbcTemplate.query(sql, dooslaRowMapper, empId);
		return result.isEmpty() ? null : result.get(0);
	}

	// 사번으로 사용자를 검색한다.
	public Map<String, String> getAccountByEmpId(String empId) {
		String sql = "SELECT * FROM accounts WHERE emp_id = ?";
		List<Map<String, String>> result = jdbcTemplate.query(sql, dooslaRowMapper, empId);
		return result.isEmpty() ? null : result.get(0);
	}

	// 닉네임으로 사용자를 검색한다.
	public Map<String, String> getAccountByNick(String nick) {
		String sql = "SELECT * FROM accounts WHERE nick = ?";
		List<Map<String, String>> result = jdbcTemplate.query(sql, dooslaRowMapper, nick);
		return result.isEmpty() ? null : result.get(0);
	}

	// ID로 사용자를 검색한다.
	public Map<String, String> getAccountByAccountId(String accountId) {
		String sql = "SELECT a.*,e.* FROM accounts a JOIN employees e ON a.emp_id = e.emp_id WHERE account_id = ?";
		List<Map<String, String>> result = jdbcTemplate.query(sql, dooslaRowMapper, accountId);
		return result.isEmpty() ? null : result.get(0);
	}

	// 1. 닉네임만 수정할 때
	public int updateNick(Account account) {
		String sql = "UPDATE accounts SET nick = ? WHERE account_id = ?";
		return jdbcTemplate.update(sql, account.getNick(), account.getAccountId());
	}

	// 2. 둘 다 수정할 때 (쉼표 추가 및 파라미터 순서 교정)
	public int updateNickAndPw(Account account) {
		String sql = "UPDATE accounts SET nick = ?, pw = ? WHERE account_id = ?";
		return jdbcTemplate.update(sql, account.getNick(), account.getPw(), account.getAccountId());
	}

	// 관리자가 모든 계정 목록을 본다.
	public List<Map<String, String>> getAllAccounts(Paging paging) {
		String sql = "SELECT a.*, e.name, e.department, e.rank FROM accounts a JOIN employees e ON a.emp_id = e.emp_id LIMIT ? OFFSET ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, paging.getLimit(), paging.getOffset());
	}

	// 관리자가 모든 계정 목록을 보고 그에 따른 카운트
	public int getCountAllAccount() {
		String sql = "SELECT COUNT(*) FROM accounts";
		return jdbcTemplate.queryForObject(sql, Integer.class);
	}

	// 정지된 계정 카운트
	public int getCountBanAccount() {
		String sql = "SELECT COUNT(*) FROM accounts WHERE is_banned = true";
		return jdbcTemplate.queryForObject(sql, Integer.class);
	}

	// 승인 대기중인 계정 카운트
	public int getCountWaitAccessAccount() {
		String sql = "SELECT COUNT(*) FROM accounts WHERE is_access = false";
		return jdbcTemplate.queryForObject(sql, Integer.class);
	}

	// 관리자가 승인 요청 대기중인 계정 목록을 본다.
	public List<Map<String, String>> getWaitAccessAccounts(Paging paging) {
		String sql = "SELECT a.*, e.name, e.department, e.rank FROM accounts a INNER JOIN employees e ON a.emp_id = e.emp_id WHERE a.is_access = 0 "
				+ "ORDER BY a.account_id DESC LIMIT ? OFFSET ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, paging.getLimit(), paging.getOffset());
	}

	// 관리자가 정지(ban) 상태의 계정 목록을 본다.
	public List<Map<String, String>> getBanAccounts(Paging paging) {
		String sql = "SELECT a.*, e.name,e.department, e.rank FROM accounts a INNER JOIN employees e ON a.emp_id = e.emp_id "
				+ "WHERE a.is_banned = 1 ORDER BY a.ban_date ASC LIMIT ? OFFSET ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, paging.getLimit(), paging.getOffset());
	}

	// 관리자가 승인 요청한 사용자의 계정을 승인한다.
	public int accessAccount(String accountId) {
		String sql = "UPDATE accounts SET is_access = true WHERE account_id = ?";
		return jdbcTemplate.update(sql, accountId);
	}

	// 관리자가 승인 요청한 사용자의 계정을 거절한다.
	public int accessNagativeAcount(String accountId) {
		String sql = "DELETE FROM accounts WHERE is_access = false AND account_id = ?";
		return jdbcTemplate.update(sql, accountId);
	}

	// 관리자가 계정을 정지 및 해제한다.
	public int banManagement(String accountId, boolean isBanned, LocalDateTime banDate) {
		String sql = "UPDATE accounts SET is_banned = ?, ban_date = ? WHERE account_id = ?";
		return jdbcTemplate.update(sql, isBanned, banDate, accountId);
	}

	// 이름으로 사용자를 검색한다
	public List<Map<String, String>> searchUserByName(String keyword, Paging paging) {
		String sql = "SELECT a.*, e.name, e.department, e.rank FROM accounts a JOIN employees e ON a.emp_id = e.emp_id "
				+ "WHERE e.name LIKE ? LIMIT ? OFFSET ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, "%" + keyword + "%", paging.getLimit(), paging.getOffset());
	}

	// 이름으로 사용자를 검색한 총 인원 수
	public int searchCountByName(String keyword) {
		String sql = "SELECT COUNT(*) FROM accounts a JOIN employees e ON a.emp_id = e.emp_id WHERE e.name LIKE ?";
		return jdbcTemplate.queryForObject(sql, Integer.class, "%" + keyword + "%");
	}

	// 사번으로 사용자를 검색한다
	public List<Map<String, String>> searchUserByEmpId(String keyword, Paging paging) {
		String sql = "SELECT a.*, e.name, e.department, e.rank FROM accounts a JOIN employees e ON a.emp_id = e.emp_id "
				+ "WHERE e.emp_id LIKE ? LIMIT ? OFFSET ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, "%" + keyword + "%", paging.getLimit(), paging.getOffset());
	}

	// 사번으로 사용자를 검색한 총 인원 수
	public int searchCountByEmpId(String keyword) {
		String sql = "SELECT COUNT(*) FROM accounts a JOIN employees e ON a.emp_id = e.emp_id WHERE e.emp_id LIKE ?";
		return jdbcTemplate.queryForObject(sql, Integer.class, "%" + keyword + "%");
	}

	// 직급으로 사용자를 검색한다
	public List<Map<String, String>> searchUserByRank(String keyword, Paging paging) {
		String sql = "SELECT a.*, e.name, e.department, e.rank FROM accounts a JOIN employees e ON a.emp_id = e.emp_id "
				+ "WHERE e.rank LIKE ? LIMIT ? OFFSET ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, "%" + keyword + "%", paging.getLimit(), paging.getOffset());

	}

	// 직급으로 사용자를 검색한 총 인원 수
	public int searchCountByRank(String keyword) {
		String sql = "SELECT COUNT(*) FROM accounts a JOIN employees e ON a.emp_id = e.emp_id WHERE e.rank LIKE ?";
		return jdbcTemplate.queryForObject(sql, Integer.class, "%" + keyword + "%");
	}

	// 부서명으로 사용자를 검색한다
	public List<Map<String, String>> searchUserByDepartment(String keyword, Paging paging) {
		String sql = "SELECT a.*, e.name, e.department, e.rank FROM accounts a JOIN employees e ON a.emp_id = e.emp_id "
				+ "WHERE e.department LIKE ? LIMIT ? OFFSET ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, "%" + keyword + "%", paging.getLimit(), paging.getOffset());
	}

	// 부서명을 사용자를 검색한 총 인원 수
	public int searchCountByDepartment(String keyword) {
		String sql = "SELECT COUNT(*) FROM accounts a JOIN employees e ON a.emp_id = e.emp_id WHERE e.department LIKE ?";
		return jdbcTemplate.queryForObject(sql, Integer.class, "%" + keyword + "%");
	}

	// 닉네임으로 사용자를 검색한다
	public List<Map<String, String>> searchUserByNick(String keyword, Paging paging) {
		String sql = """
				SELECT a.*,e.name,e.department, e.rank
				FROM accounts a JOIN employees e ON a.emp_id = e.emp_id "
				WHERE a.nick LIKE ? LIMIT ? OFFSET ?
				""";
		return jdbcTemplate.query(sql, dooslaRowMapper, "%" + keyword + "%", paging.getLimit(), paging.getOffset());
	}

	// 닉네임으로 사용자를 검색한 총 인원 수
	public int searchCountByNick(String keyword) {
		String sql = "SELECT COUNT(*) FROM accounts a JOIN employees e ON a.emp_id = e.emp_id WHERE a.nick LIKE ?";
		return jdbcTemplate.queryForObject(sql, Integer.class, "%" + keyword + "%");
	}

	// 특정유저를 상세보기한다
	public List<Map<String, String>> userDetail(String accountId) {
		String sql = "SELECT a.*, e.name, e.department, e.rank FROM accounts a JOIN employees e ON a.emp_id = e.emp_id "
				+ "WHERE a.account_id = ?";
		return jdbcTemplate.query(sql, dooslaRowMapper, accountId);
	}

	// 관리자인지 확인한다 (특정 사용자의 ID로 조회)
	public List<Map<String, String>> checkAdmin(String accountId) {

		String sql = "SELECT a.*, e.name, e.department, e.rank " + "FROM accounts a "
				+ "JOIN employees e ON a.emp_id = e.emp_id " + "WHERE a.account_id = ? AND a.is_admin = true";

		return jdbcTemplate.query(sql, dooslaRowMapper, accountId);
	}

	// 비밀번호 재발급 요청
	public int passwordReset(Account account, Employee employee) {
		String sql = "UPDATE accounts a JOIN employees e ON a.emp_id = e.emp_id SET pw = ? WHERE e.email=?";
		return jdbcTemplate.update(sql, account.getPw(), employee.getEmail());
	}

	// 사번으로 아이디 찾기
	public Map<String, String> findAccountIdByEmpId(String empId) {
		String sql = "SELECT a.account_id FROM accounts a JOIN employees e ON a.emp_id = e.emp_id WHERE e.emp_id=?";
		List<Map<String, String>> result = jdbcTemplate.query(sql, dooslaRowMapper, empId);
		return result.isEmpty() ? null : result.get(0);
	}

	// 모든 회원 목록 조회
	public List<String> getAllUser() {
		String sql = "SELECT account_id FROM accounts";
		return jdbcTemplate.queryForList(sql, String.class);
	}
}