package org.green.doosla.controller;

import java.io.IOException;
import java.util.Map;

import org.green.doosla.model.Paging;
import org.green.doosla.model.QnaPost;
import org.green.doosla.service.FileService;
import org.green.doosla.service.QnaService;
import org.green.doosla.util.DooslaLogger;
import org.springframework.http.MediaType;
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
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@CrossOrigin(originPatterns = "http://*:*", allowCredentials = "true")
@RestController
@RequestMapping("/api/qna-posts")
public class QnaController extends DooslaLogger {

	private QnaService qnaService;
	private FileService fileService;

	public QnaController(QnaService qnaService, FileService fileService) {
		this.qnaService = qnaService;
		this.fileService = fileService;
	}

	// 내가 작성한 문의글 조회(페이징)
	@GetMapping("/my/{id}")
	public ResponseEntity<Map<String, Object>> getQnaPosts(
			@PathVariable("id") String accountId,
			@RequestParam(defaultValue = "10") int size, 
			@RequestParam(defaultValue = "1") int page) {
		logger.info("내가 작성한 문의글 조회 요청...");
		Paging paging = new Paging(size, page);
		return ResponseEntity.ok(qnaService.getQuestionListByAccountId(accountId, paging));
	}

	// 문의글 조회
	@GetMapping("/{no}")
	public ResponseEntity<Map<String, Object>> getQnaPostDetail(@PathVariable("no") Long qnaNo) {
		logger.info("문의글 조회 요청...");
		return ResponseEntity.ok(qnaService.getQnaPostDetail(qnaNo));
	}

	// 문의글 작성
	@PostMapping(consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
	public ResponseEntity<?> writeQnaPost(
			@RequestPart("qnaPost") Map<String, String> payload,
			@RequestPart(value = "files", required = false) MultipartFile[] uploadFiles) {

		logger.info("문의글 작성 요청...");
		QnaPost qnaPost = new QnaPost();
		qnaPost.setAccountId(payload.get("accountId"));
		qnaPost.setTypeTitle(payload.get("typeTitle"));
		qnaPost.setQContent(payload.get("qContent"));

		Long newQuestionNo = qnaService.writeQuestionPost(qnaPost);

		if (newQuestionNo != null) {
			if (uploadFiles != null && uploadFiles.length > 0) {
				try {
					for (MultipartFile file : uploadFiles) {
						fileService.uploadFileToQna(file, newQuestionNo, false);
					}
					logger.info(newQuestionNo + "번 문의글 파일 정상 로드");
				} catch (IOException e) {
					return ResponseEntity.internalServerError().body("FILE UPLOAD ERROR");
				}
			}
			return ResponseEntity.ok("SUCCESS");
		} else {
			return ResponseEntity.badRequest().body("FAILED WRITE QNAPOST");
		}
	}

	// 문의글 수정
	@PutMapping("/{no}")
	public ResponseEntity<String> updateQnaPost(@PathVariable("no") Long qnaNo, @RequestBody QnaPost qnaPost) {
		logger.info("문의글 수정 요청...");
		qnaPost.setQnaNo(qnaNo);
		if (qnaService.updateQuestionPost(qnaPost) == 1) {
			return ResponseEntity.ok("SUCCESS");
		} else {
			return ResponseEntity.badRequest().body("FAILED UPDATE QNAPOST");
		}

	}
}
