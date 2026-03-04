package org.green.doosla.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.green.doosla.model.Account;
import org.green.doosla.model.Employee;
import org.green.doosla.model.Paging;
import org.green.doosla.repository.AccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AccountService {

	private AccountRepository accountRepository;
	private final PasswordEncoder passwordEncoder;

	public AccountService(AccountRepository accountRepository, PasswordEncoder passwordEncoder) {
		this.accountRepository = accountRepository;
		this.passwordEncoder = passwordEncoder;
	}

	public int requestAccount(Account account) {
		account.setPw(passwordEncoder.encode(account.getPw()));
		return accountRepository.requestAccount(account);
	}

	public Map<String, String> getAccountByNick(String nick) {
		return accountRepository.getAccountByNick(nick);
	}

	public Map<String, String> getAccountByAccountId(String accountId) {
		return accountRepository.getAccountByAccountId(accountId);
	}

	public Map<String, String> getEmployeeByEmpId(String empId) {
		return accountRepository.getEmployeeByEmpId(empId);
	}

	public Map<String, String> getAccountByEmpId(String empId) {
		return accountRepository.getAccountByEmpId(empId);
	}

	public int updateAccount(Account account) {
		if (account.getPw() != null && !account.getPw().isEmpty()) {
			account.setPw(passwordEncoder.encode(account.getPw()));
			return accountRepository.updateNickAndPw(account);
		} else {
			return accountRepository.updateNick(account);
		}
	}

	// 모든 계정 목록 조회 (페이징 적용)
	public Map<String, Object> getAllAccounts(Paging paging) {
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("userList", accountRepository.getAllAccounts(paging));
		result.put("totalCount", accountRepository.getCountAllAccount());
		return result;
	}

	// 승인 대기 계정 목록 조회 (페이징 적용)
	public Map<String, Object> getAccessWaitAccounts(Paging paging) {
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("userList", accountRepository.getWaitAccessAccounts(paging));
		result.put("totalCount", accountRepository.getCountWaitAccessAccount());
		return result;
	}

	// 정지 계정 목록 조회 (페이징 적용)
	public Map<String, Object> getBanAccounts(Paging paging) {
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("userList", accountRepository.getBanAccounts(paging));
		result.put("totalCount", accountRepository.getCountBanAccount());
		return result;
	}

	// 계정 승인 처리
	public int accountAccessManagement(String accountId, boolean permission) {
		return permission ? accountRepository.accessAccount(accountId)
				: accountRepository.accessNagativeAcount(accountId);
	}

	// 계정 정지 관리
	public int banManagement(String accountId, boolean isBanned) {
		LocalDateTime banDate = isBanned ? LocalDateTime.now() : null;
		return accountRepository.banManagement(accountId, isBanned, banDate);
	}

	// 유저의 총유저/승인대기유저/밴유저 카운트
	public Map<String, Object> countDetail() {
		Map<String, Object> result = new HashMap<>();
		result.put("totalCount", accountRepository.getCountAllAccount());
		result.put("accessCount", accountRepository.getCountWaitAccessAccount());
		result.put("banCount", accountRepository.getCountBanAccount());
		return result;
	}

	// 이름으로 검색한다
	public Map<String, Object> searchUserByName(String keyword, Paging paging) {
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("userList", accountRepository.searchUserByName(keyword, paging));
		result.put("totalCount", accountRepository.searchCountByName(keyword));
		return result;
	}

	// 사번으로 검색한다
	public Map<String, Object> searchUserByEmpId(String keyword, Paging paging) {
		Map<String, Object> result = new HashMap<>();
		result.put("userList", accountRepository.searchUserByEmpId(keyword, paging));
		result.put("totalCount", accountRepository.searchCountByEmpId(keyword));
		return result;
	}

	// 부서로 검색한다
	public Map<String, Object> searchUserByDepartment(String keyword, Paging paging) {
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("userList", accountRepository.searchUserByDepartment(keyword, paging));
		result.put("totalCount", accountRepository.searchCountByDepartment(keyword));
		return result;
	}

	// 직급으로 검색한다
	public Map<String, Object> searchUserByRank(String keyword, Paging paging) {
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("userList", accountRepository.searchUserByRank(keyword, paging));
		result.put("totalCount", accountRepository.searchCountByRank(keyword));
		return result;
	}

	// 닉네임으로 검색한다
	public Map<String, Object> searchUserByNick(String keyword, Paging paging) {
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("userList", accountRepository.searchUserByNick(keyword, paging));
		result.put("totalCount", accountRepository.searchCountByNick(keyword));
		return result;
	}

	// 유저 상세 보기 한다
	public List<Map<String, String>> userDetail(String accountId) {
		return accountRepository.userDetail(accountId);
	}

	// 관리자 인지 확인한다
	public List<Map<String, String>> checkAdmin(String accountId) {
		return accountRepository.checkAdmin(accountId);
	}

	// 비밀번호 재설정 요청시 이메일 인증
	public int passwordReset(Account account, Employee employee) {
		account.setPw(passwordEncoder.encode(account.getPw()));
		return accountRepository.passwordReset(account, employee);
	}

	// 아이디 찾기
	public Map<String, String> findAccountIdByEmpId(String empId) {
		return accountRepository.findAccountIdByEmpId(empId);
	}

}