package org.green.doosla.controller;

import java.util.Map;

import org.green.doosla.model.Comment;
import org.green.doosla.model.Paging;
import org.green.doosla.service.CommentService;
import org.green.doosla.util.DooslaLogger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(originPatterns = "http://*:*", allowCredentials = "true")
@RestController
@RequestMapping("/api/comments")
public class CommentController extends DooslaLogger{

	private CommentService commentService;

	public CommentController(CommentService commentService) {
		this.commentService = commentService;
	}

	// 내가 작성한 댓글 목록 조회(페이징)
	@GetMapping("/my/{id}")
	public ResponseEntity<Map<String, Object>> getCommentByAccountId(
			@PathVariable("id") String accountId,
			@RequestParam(required = false) int page,
			@RequestParam(required = false) int size) {
	
		logger.info("내가 작성한 댓글 목록 조회 요청...");
		Paging paging = new Paging(size, page);
		return ResponseEntity.ok(commentService.getCommentByAccountId(accountId, paging));
	}

	// 댓글,답글 작성
	@PostMapping
	public ResponseEntity<String> writeComment(@RequestBody Comment comment) {
		logger.info("댓글 답글 작성 요청...");
		int result = comment.getReplyNo() != null ? commentService.addReply(comment)
				: commentService.addComment(comment);
		return result == 1 ? ResponseEntity.ok("SUCCESS") : ResponseEntity.badRequest().body("FAILED WRITE COMMENT");
	}

	// 댓글,답글 수정
	@PutMapping("/{no}")
	public ResponseEntity<String> updateComment(
			@PathVariable("no") Long commentNo,
			@RequestBody Comment comment) {
		
		logger.info("댓글 답글 수정 요청...");
		comment.setCommentNo(commentNo);
		return commentService.updateComment(comment) == 1 ? ResponseEntity.ok("SUCCESS")
				: ResponseEntity.badRequest().body("FAILED UPDATE COMMENT");
	}

	// 댓글,답글 삭제
	@DeleteMapping("/{no}")
	public ResponseEntity<String> deleteComment(@PathVariable("no") Long commentNo) {
		logger.info("댓글 답글 삭제 요청...");
		return commentService.deleteComment(commentNo) == 1 ? ResponseEntity.ok("SUCCESS")
				: ResponseEntity.badRequest().body("FAILED DELETE COMMENT");
	}
}
