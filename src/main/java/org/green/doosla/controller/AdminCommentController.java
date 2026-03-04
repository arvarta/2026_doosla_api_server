package org.green.doosla.controller;

import java.util.List;
import java.util.Map;

import org.green.doosla.model.Paging;
import org.green.doosla.service.CommentService;
import org.green.doosla.util.DooslaLogger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(originPatterns = "http://*:*", allowCredentials = "true")
@RestController
@RequestMapping("/api/admin")
public class AdminCommentController extends DooslaLogger {
	private CommentService commentService;

	public AdminCommentController(CommentService commentService) {
		this.commentService = commentService;
	}

	// 전체 관리자 댓글 조회 및 검색
	@GetMapping("/comments")
	public ResponseEntity<?> getCommentList(
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) String searchType,
			@RequestParam(defaultValue = "1") int page,
			@RequestParam(defaultValue = "10") int size) {
		
		logger.info("댓글 조회 및 검색 요청...");
		Paging paging = new Paging(size, page);
		Map<String, Object> commentList = commentService.getCommentList(false, keyword, searchType, paging);
		return ResponseEntity.ok(commentList);
	}

	// 삭제 관리자 댓글 조회 및 검색
	@GetMapping("/comments/archived")
	public ResponseEntity<?> getDeletedCommentList(
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) String searchType, 
			@RequestParam(defaultValue = "1") int page,
			@RequestParam(defaultValue = "10") int size) {

		logger.info("댓글 조회 및 검색 요청...");
		Paging paging = new Paging(size, page);
		Map<String, Object> commentList = commentService.getCommentList(true, keyword, searchType, paging);
		return ResponseEntity.ok(commentList);
	}

	// 댓글 소프트 삭제
	@PutMapping("/comments/archived")
	public ResponseEntity<?> softDeletedComment(@RequestBody List<Long> commentsNo) {
		logger.info("댓글 삭제 요청....");

		int result = 0;
		for (Long commentNo : commentsNo) {
			result += commentService.deleteComment(commentNo);
		}
		if (result > 0) {
			return ResponseEntity.ok("SUCCESS");
		} else {

			return ResponseEntity.badRequest().body("FAILED DELETE");
		}
	}

	// 삭제된 댓글 복구
	@PutMapping("/comments/restored")
	public ResponseEntity<?> recoveryComment(@RequestBody List<Long> commentsNo) {
		logger.info("댓글 복원 요청...");

		int result = 0;
		for (Long commentNo : commentsNo) {
			result += commentService.recoveryComment(commentNo);
		}
		if (result > 0) {
			return ResponseEntity.ok("SUCCESS");
		} else {
			return ResponseEntity.badRequest().body("FAILED RECOVERY");
		}
	}

	// 삭제된 댓글 하드삭제
	@DeleteMapping("/comments")
	public ResponseEntity<?> hardDeleteComment(@RequestBody List<Long> commentsNo) {
		logger.info("댓글 하드 삭제 요청...");

		int result = 0;
		for (Long commentNo : commentsNo) {
			result += commentService.hardDeleteComment(commentNo);
			System.out.println(commentNo);
		}
		if (result > 0) {
			return ResponseEntity.ok("SUCCESS");
		} else {
			return ResponseEntity.badRequest().body("FAILED HARD DELETE");
		}
	}

}
