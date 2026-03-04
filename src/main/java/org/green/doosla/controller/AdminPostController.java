package org.green.doosla.controller;

import java.util.List;
import java.util.Map;

import org.green.doosla.model.Paging;
import org.green.doosla.model.Post;
import org.green.doosla.service.AccountService;
import org.green.doosla.service.FileService;
import org.green.doosla.service.PostService;
import org.green.doosla.util.DooslaLogger;
import org.springframework.http.HttpStatus;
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

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@RestController
@CrossOrigin(originPatterns = "http://*:*", allowCredentials = "true")
@RequestMapping("/api/admin")
public class AdminPostController extends DooslaLogger {

	private PostService postService;
	private FileService fileService;

	private AccountService accountService;

	public AdminPostController(PostService postService, FileService fileService, AccountService accountService) {
		this.postService = postService;
		this.fileService = fileService;
		this.accountService = accountService;
	}

	@PostMapping(value = "/posts", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
	public ResponseEntity<String> writeNotice(
			@RequestPart("post") Post post,
			@RequestPart(value = "files", required = false) 
			MultipartFile[] uploadFiles,
			@RequestParam String accountId) {

		logger.info("관리자 게시글 및 파일 통합 작성 요청...");

		// 1. 관리자 권한 체크
		List<Map<String, String>> admin = accountService.checkAdmin(accountId);
		if (admin.isEmpty()) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("NO ADMIN");
		}

		// 2. 허용된 게시판 번호인지 확인 (1: 공지, 2: 자료, 7: 식단 등)
		if (post.getBoardNo() == 1 || post.getBoardNo() == 2 || post.getBoardNo() == 7) {

			// 3. 게시글 저장 및 생성된 postNo 획득
			Long newPostNo = postService.writePost(post);

			if (newPostNo != null) {
				// 4. 파일이 있으면 업로드 진행
				if (uploadFiles != null && uploadFiles.length > 0) {
					try {
						for (MultipartFile file : uploadFiles) {
							fileService.uploadFile(file, newPostNo);
						}
						logger.info("관리자 게시글[" + newPostNo + "] 파일 업로드 완료");
					} catch (Exception e) {
						return ResponseEntity.internalServerError().body("FILE UPLOAD ERROR");
					}
				}
				return ResponseEntity.ok("SUCCESS");
			} else {
				return ResponseEntity.badRequest().body("FAILED WRITE NOTICE");
			}
		}

		return ResponseEntity.badRequest().body("WRONG BOARD ACCESS");
	}

	// 게시글 삭제(소프트삭제)
	@PutMapping("/posts/archived")
	public ResponseEntity<?> softDeletePost(@RequestBody List<Long> postsNo) {
		logger.info("게시글 삭제 요청...");
		int result = postService.deletePosts(postsNo);
		if (result > 0) {
			return ResponseEntity.ok("SUCCESS");
		} else {
			return ResponseEntity.badRequest().body("FAILED SOFT DELETE");
		}

	}

	// 게시글 복원(is_deleted = false 를 true로 반환)
	@PutMapping("/posts/restored")
	public ResponseEntity<?> recoveryPost(@RequestBody List<Long> postsNo) {
		logger.info("게시글 복원 요청");
		int result = postService.recoveryPost(postsNo);
		if (result > 0) {
			return ResponseEntity.ok("SUCCESS");
		} else {
			return ResponseEntity.badRequest().body("FAILED RECOVERY");
		}
	}

	// 게시글 하드 삭제
	@DeleteMapping("/posts")
	public ResponseEntity<?> hardDeletePost(@RequestBody List<Long> postsNo) {
		logger.info("게시글 삭제 요청");
		int result = postService.hardDeletePost(postsNo);
		if (result > 0) {
			return ResponseEntity.ok("SUCCESS");
		} else {
			return ResponseEntity.badRequest().body("FAILED HARD DELETE");
		}
	}

	// 게시글 조회 (관리자용)
	@GetMapping("posts/{no}")
	public ResponseEntity<?> findDeletedPost(@PathVariable("no") Integer categoryNo,
			@RequestParam(required = false) String type,
			@RequestParam(required = false) String keyword,
			@RequestParam(defaultValue = "1") int page,
			@RequestParam(defaultValue = "10") int size,
			boolean isDeleted) {

		logger.info("삭제 글 조회 요청 - 검색타입: " + type + ", 키워드: " + keyword);

		// 네가 이미 가지고 있는 페이징 객체 사용
		Paging paging = new Paging(size, page);

		Map<String, Object> postListData = postService.getPostList(paging, type, keyword, categoryNo, isDeleted);
		if (postListData == null) {
			return ResponseEntity.badRequest().body("NO LIST");
		}

		return ResponseEntity.ok(postListData);
	}

	// 삭제된 게시글 상세 조회
	@GetMapping("/deleted-post/{no}/{accountId}")
	public ResponseEntity<Map<String, Object>> getPostDetailByDeleted(@PathVariable("no") Long postNo,
			@PathVariable String accountId) {

		logger.info(postNo + "번 삭제된게시글 요청...");
		// 게시글 조회수 업데이트
		// 게시글 조회
		return ResponseEntity.ok(postService.getPostByDeleted(postNo, accountId));
	}

	// 복수의 고정글 설정, 해제
	@PutMapping("/fix-posts")
	public ResponseEntity<?> fixPosts(@RequestBody Map<String, Object> payload) {
		logger.info("고정글 지정 시도...");

		boolean isFixed = (boolean) payload.get("isFixed");
		ObjectMapper mapper = new ObjectMapper();

		List<Long> postsNo = mapper.convertValue(payload.get("postsNo"), new TypeReference<List<Long>>() {
		});

		int result = postService.fixPosts(postsNo, isFixed);
		if (result > 0) {
			return ResponseEntity.ok("SUCCESS");
		} else {
			return ResponseEntity.badRequest().body("FAILED FIX");
		}
	}
}
