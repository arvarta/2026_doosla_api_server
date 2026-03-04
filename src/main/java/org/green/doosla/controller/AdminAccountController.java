package org.green.doosla.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.green.doosla.model.Paging;
import org.green.doosla.service.AccountService;
import org.green.doosla.service.BoardAccessService;
import org.green.doosla.util.DooslaLogger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

@CrossOrigin(originPatterns = "http://*:*", allowCredentials = "true")
@RestController
@RequestMapping("/api/admin")
public class AdminAccountController extends DooslaLogger {

	private AccountService accountService;
	private BoardAccessService boardAccessService;

	public AdminAccountController(AccountService accountService, BoardAccessService boardAccessService) {
		this.accountService = accountService;
		this.boardAccessService = boardAccessService;
	}

	// 총유저수(총유저||가입 대기유저||정지된 유저)를 받아오는 메서드
	@GetMapping("/users-info")
	public ResponseEntity<?> getTotalUser() {

		Map<String, Object> accountStatus = accountService.countDetail();

		logger.info("유저수 조회 요청...");

		return ResponseEntity.ok(accountStatus);
	}

	// 승인 대기 유저 리스트 목록
	@GetMapping("/access-users")
	public ResponseEntity<Map<String, Object>> accessList(
			@RequestParam(defaultValue = "1") int page,
			@RequestParam(defaultValue = "10") int size) {

		logger.info("승인 대기 목록 요청...");

		Paging paging = new Paging(size, page);

		return ResponseEntity.ok(accountService.getAccessWaitAccounts(paging));
	}

	// 승인 대기 유저 허용 및 거절
	@PutMapping("/users/{id}/access")
	public ResponseEntity<?> accessManager(@PathVariable("id") String accountId,
			@RequestBody Map<String, Object> payload) {

		boolean isAccess = (boolean) payload.get("isAccess");

		logger.info("계정 관리 요청 - ID: " + accountId + ", 승인여부: " + isAccess);

		int result = accountService.accountAccessManagement(accountId, isAccess);

		if (result > 0) {
			boardAccessService.giveDefaultBoardAccess(accountId);
			return ResponseEntity.ok("SUCCESS ACCESS");
		} else {
			return ResponseEntity.ok("SUCCESS NAGATIVE ACCESS");
		}
	}

	// 유저 정지 및 해제 관리
	@PutMapping("/users/{id}/ban")
	public ResponseEntity<?> BanManagement(@PathVariable("id") String accountId,
			@RequestBody Map<String, Object> payload) {
		boolean isBanned = payload.get("isBanned") != null ? (boolean) payload.get("isBanned") : true;

		int result = accountService.banManagement(accountId, isBanned);

		if (result == 1) {

			String message = isBanned ? "BAN_SUCCESS" : "UNBAN_SUCCESS";
			logger.info("유저 정지 및 해제 요청중...." + message);
			return ResponseEntity.ok(message);
		} else {

			logger.info("정지 및 해제 요청실패");
			return ResponseEntity.badRequest().body("FAILED TO UPDATE");
		}
	}

	// 정지된 유저 리스트 조회요청
	@GetMapping("ban-users")
	public ResponseEntity<?> getBanUserList(
			@RequestParam(defaultValue = "1") int page,
			@RequestParam(defaultValue = "10") int size) {
		Paging paging = new Paging(size, page);

		Map<String, Object> banUserList = accountService.getBanAccounts(paging);
		logger.info("밴리스트 요청");
		return ResponseEntity.ok(banUserList);
	}

	// 유저 검색
	@GetMapping("/users")
	public ResponseEntity<Map<String, Object>> getUserList(
			@RequestParam(required = false) String type,
			@RequestParam(required = false) String keyword, 
			@RequestParam(defaultValue = "1") int page,
			@RequestParam(defaultValue = "10") int size) {

		logger.info("유저 검색 요청중...");
		Map<String, Object> userListData = new HashMap<String, Object>();

		Paging paging = new Paging(size, page);
		if (type != null && keyword != null) {
			if ("name".equals(type)) {
				userListData = accountService.searchUserByName(keyword, paging);
			} else if ("empId".equals(type)) {

				userListData = accountService.searchUserByEmpId(keyword, paging);
			} else if ("department".equals(type)) {

				userListData = accountService.searchUserByDepartment(keyword, paging);
			} else if ("rank".equals(type)) {

				userListData = accountService.searchUserByRank(keyword, paging);
			} else if ("nick".equals(type)) {

				userListData = accountService.searchUserByNick(keyword, paging);
			}
		} else {
			userListData = accountService.getAllAccounts(paging);
		}
		return ResponseEntity.ok(userListData);
	}

	// 유저 상세보기
	@GetMapping("/users/{id}")
	public ResponseEntity<?> viewUserDetail(@PathVariable("id") String accountId) {
		List<Map<String, String>> userDetail = accountService.userDetail(accountId);
		logger.info("유저 상세보기 요청중...");
		return ResponseEntity.ok(userDetail);
	}

}
