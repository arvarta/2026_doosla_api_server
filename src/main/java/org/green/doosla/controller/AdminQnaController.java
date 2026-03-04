package org.green.doosla.controller;

import java.io.IOException;
import java.util.Map;

import org.green.doosla.model.Paging;
import org.green.doosla.model.QnaPost;
import org.green.doosla.service.FileService;
import org.green.doosla.service.QnaService;
import org.green.doosla.util.DooslaLogger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@CrossOrigin(originPatterns = "http://*:*", allowCredentials = "true")
@RestController
@RequestMapping("/api/admin")
public class AdminQnaController extends DooslaLogger {

	private QnaService qnaService;
	private FileService fileService;

	public AdminQnaController(QnaService qnaService, FileService fileService) {
		this.qnaService = qnaService;
		this.fileService = fileService;
	}

	// 답변 글 작성 요청
	@PostMapping("/qna-posts")
	public ResponseEntity<?> writeAnswer(@RequestPart("qnaPost") Map<String, String> payload,
			@RequestPart(value = "files", required = false) MultipartFile[] uploadFiles) {
		logger.info("문의 답변 작성 요청..");

		QnaPost qnaPost = new QnaPost();

		Long qnaNo = Long.parseLong(String.valueOf(payload.get("qnaNo")));
		qnaPost.setQnaNo(qnaNo);
		qnaPost.setAContent(payload.get("aContent"));

		int result = qnaService.writeAnswerPost(qnaPost);

		if (result > 0) {
			if (uploadFiles != null && uploadFiles.length > 0) {
				try {
					for (MultipartFile file : uploadFiles) {

						fileService.uploadFileToQna(file, qnaNo, true);
					}
					logger.info(qnaNo + "번 문의글 파일 정상 로드");
				} catch (IOException e) {
					return ResponseEntity.internalServerError().body("FILE UPLOAD ERROR");
				}
			}
			return ResponseEntity.ok("SUCCESS");
		} else {
			return ResponseEntity.badRequest().body("FAILED WRITE QNAPOST");
		}
	}

	// 문의 글 리스트 조회
	@GetMapping("/qna-posts")
	public ResponseEntity<?> getQnaList(
			@RequestParam(defaultValue = "true") boolean isAnswered,
			@RequestParam(defaultValue = "1") int page, 
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(required = false) String keyword, String typeTitle,
			@RequestParam(required = false) String searchType) {

		Paging paging = new Paging(size, page);
		logger.info("문의 글 리스트 조회 요청");
		Map<String, Object> qnaList = qnaService.getQnaList(paging, isAnswered, keyword, typeTitle, searchType);
		return ResponseEntity.ok(qnaList);
	}

}
