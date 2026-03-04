
package org.green.doosla.controller;

import java.util.List;
import java.util.Map;

import org.green.doosla.model.Board;
import org.green.doosla.repository.AccountRepository;
import org.green.doosla.service.BoardAccessService;
import org.green.doosla.service.BoardService;
import org.green.doosla.util.DooslaLogger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@RestController
@CrossOrigin(originPatterns = "http://*:*", allowCredentials = "true")
@RequestMapping("/api/admin/boards")
public class AdminBoardController extends DooslaLogger {

	private AccountRepository accountRepository;
	private BoardService boardService;
	private BoardAccessService boardAccessService;

	public AdminBoardController(AccountRepository accountRepository, BoardService boardService,
			BoardAccessService boardAccessService) {
		this.accountRepository = accountRepository;
		this.boardService = boardService;
		this.boardAccessService = boardAccessService;
	}

	// 게시판 생성
	@PostMapping
	public ResponseEntity<?> createBoard(@RequestBody Map<String, Object> payload) {

		Integer categoryNo = (Integer) payload.get("categoryNo");
		String name = (String) payload.get("name");
		ObjectMapper mapper = new ObjectMapper();

		List<String> accountIds = mapper.convertValue(payload.get("accountIds"), new TypeReference<List<String>>() {
		});

		int result = 0;
		if (categoryNo == 6) {
			logger.info("자유 게시판 생성 요청");
			List<String> allAccountIds = accountRepository.getAllUser();
			result = boardService.createBoardWithPermissions(name, 6, allAccountIds);
			if (result > 0) {
				return ResponseEntity.ok("SUCCESS");
			} else {
				return ResponseEntity.badRequest().body("FAILED CREATE BOARD");
			}
		}

		if (categoryNo == 3 || categoryNo == 4) {
			logger.info("권한 게시판 생성 요청");

			// 리팩토링 예정....
			accountIds.add("admin");

			result = boardService.createBoardWithPermissions(name, categoryNo, accountIds);

			if (result > 0) {
				return ResponseEntity.ok("SUCCESS");
			} else {
				return ResponseEntity.badRequest().body("FAILED CREATE BOARD");
			}

		}
		return ResponseEntity.badRequest().body("FAILED CREATE BOARD");

	}

	// 게시판 삭제
	@DeleteMapping("/{no}")
	public ResponseEntity<?> deleteBoard(@PathVariable("no") Integer boardNo) {
		logger.info("게시판 삭제 요청:" + boardNo);
		int result = boardService.deleteBoard(boardNo);
		if (result == 1) {
			return ResponseEntity.ok("SUCCESS");
		} else {
			return ResponseEntity.badRequest().body("FAILED DELETE");
		}
	}

	// 게시판 수정
	@PutMapping("/{no}")
	public ResponseEntity<?> updateBoard(@PathVariable("no") Integer boardNo, @RequestBody Board board) {

		board.setBoardNo(boardNo);
		logger.info("게시판 수정 요청:" + boardNo + board.getName());
		int result = boardService.updateBoard(board);
		if (result == 1) {
			return ResponseEntity.ok("SUCCESS");

		} else {
			return ResponseEntity.badRequest().body("FAILED UPDATE");
		}
	}

	@PutMapping("/{no}/access")
	public ResponseEntity<?> updateBoardAccess(@PathVariable("no") Integer no,
			@RequestBody Map<String, Object> payload) {
		logger.info("게시판 권한 수정 요청...");

		boolean isAccess = (boolean) payload.get("isAccess");

		@SuppressWarnings("unchecked")
		List<String> accountIds = (List<String>) payload.get("accountIds");

		int result = boardAccessService.updateBoardAccess(isAccess, no, accountIds);

		if (result >= 0) {
			return ResponseEntity.ok("SUCCESS");
		} else {
			return ResponseEntity.badRequest().body("FAILED BOARD ACCESS");
		}
	}
}