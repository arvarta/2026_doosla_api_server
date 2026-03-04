package org.green.doosla.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.green.doosla.model.Paging;
import org.green.doosla.model.Post;
import org.green.doosla.service.FileService;
import org.green.doosla.service.PostService;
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
@RequestMapping("/api/posts")
public class PostController extends DooslaLogger {

	private PostService postService;
	private FileService fileService;

	public PostController(PostService postService, FileService fileService) {
		this.postService = postService;
		this.fileService = fileService;
	}

	// 내가 작성한 글 목록 조회(페이징)
	@GetMapping("/my/{id}")
	public ResponseEntity<Map<String, Object>> getPostByAccountId(
			@PathVariable("id") String accountId,
			@RequestParam(required = false) int page,
			@RequestParam(required = false) int size) {

		logger.info("내가 작성한 글 목록 조회 요청...");
		Paging paging = new Paging(size, page);
		return ResponseEntity.ok(postService.getPostByAccountId(accountId, paging));
	}

	// 통합 검색(페이징)
	@GetMapping
	public ResponseEntity<?> getTotalSearch(
			@RequestParam(required = false) String type,
			@RequestParam(required = false) String keyword,
			@RequestParam(defaultValue = "1") int page,
			@RequestParam(defaultValue = "10") int size) {

		logger.info("검색 요청...");

		Map<String, Object> searchListData = new HashMap<String, Object>();
		Paging paging = new Paging(size, page);
		if (type != null && keyword != null) {
			if ("title".equals(type)) {
				searchListData = postService.searchPostByTitle(keyword, paging);
			} else if ("nick".equals(type)) {
				searchListData = postService.searchPostByNick(keyword, paging);
			} else if ("content".equals(type)) {
				searchListData = postService.searchPostByContent(keyword, paging);
			} else if ("name".equals(type)) {
				searchListData = postService.searchPostByEmployeeName(keyword, paging);
			} else {
				searchListData = postService.searchPostAll(keyword, paging);
			}
		} else {
			return ResponseEntity.badRequest().body("WRONG ACCESS");
		}
		System.out.println(searchListData);
		return ResponseEntity.ok(searchListData);
	}

	// 게시글 조회
	@GetMapping("/{no}/{accountId}/post")
	public ResponseEntity<Map<String, Object>> getPostDetail(@PathVariable("no") Long postNo,
			@PathVariable String accountId) {
		logger.info(postNo + "번 게시글 요청...");
		// 게시글 조회수 업데이트
		postService.addViews(postNo);

		// 게시글 조회
		return ResponseEntity.ok(postService.getPostDetail(postNo, accountId));
	}

	// 게시글 작성
	@PostMapping(consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
	public ResponseEntity<String> writePost(@RequestPart("post") Post post,
			@RequestPart(value = "files", required = false) MultipartFile[] uploadFiles) {

		logger.info("게시글 작성 요청...");

		// 1. 서비스의 writePost 호출
		Long newPostNo = postService.writePost(post);

		if (newPostNo != null) {
			// 2. 파일 업로드 공통 메서드 호출
			return handleFileUpload(newPostNo, uploadFiles, "SUCCESS");
		} else {
			return ResponseEntity.badRequest().body("FAILED WRITE POST");
		}
	}

	// 게시글 수정
	@PutMapping(value = "/{no}", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
	public ResponseEntity<?> updatePost(@PathVariable("no") Long postNo, @RequestPart("post") Post post,
			@RequestPart(value = "files", required = false) MultipartFile[] uploadFiles) {

		logger.info("게시글 수정 요청...");

		int result = postService.updatePost(post.getTitle(), post.getContent(), post.isCmtable(), postNo);

		if (result > 0) {
			// 2. 파일 업로드 공통 메서드 호출
			return handleFileUpload(postNo, uploadFiles, "SUCCESS");
		} else {
			return ResponseEntity.badRequest().body("FAILED UPDATE POST");
		}
	}

	// 파일 저장 로직 중복 제거
	private ResponseEntity<String> handleFileUpload(Long postNo, MultipartFile[] uploadFiles, String successMsg) {
		if (uploadFiles != null && uploadFiles.length > 0) {
			try {
				for (MultipartFile file : uploadFiles) {
					if (!file.isEmpty()) {
						fileService.uploadFile(file, postNo);
					}
				}
				logger.info(postNo + "번 게시글에 파일 업로드 완료");
			} catch (Exception e) {
				logger.error("파일 업로드 에러: ", e);
				return ResponseEntity.internalServerError().body("FILE UPLOAD ERROR");
			}
		}
		return ResponseEntity.ok(successMsg);
	}

	// 게시글 삭제
	@DeleteMapping("/{no}")
	public ResponseEntity<String> deletePost(@PathVariable("no") Long postNo) {
		logger.info("게시글 삭제 요청...");
		List<Long> result = new ArrayList<>();
		result.add(postNo);

		return postService.deletePosts(result) > 0 ? ResponseEntity.ok("SUCCESS")
				: ResponseEntity.badRequest().body("FAILED DELETE POST");
	}

	// 게시글 추천
	@PostMapping("/{no}/likes")
	public ResponseEntity<String> likePost(@PathVariable("no") Long postNo, @RequestBody Map<String, String> payload) {

		logger.info("게시글 추천 요청...");
		return postService.addLike(postNo, payload.get("accountId")) == 1 ? ResponseEntity.ok("SUCCESS")
				: ResponseEntity.badRequest().body("FAILED LIKE POST");
	}

	// 게시글 내 추천 여부
	@GetMapping("/{no}/{id}")
	public ResponseEntity<Boolean> getMyLikes(@PathVariable("no") Long postNo, @PathVariable("id") String accountId) {

		logger.info("게시글 내 추천 여부 요청...");

		// 게시글 내 추천 여부 조회
		return ResponseEntity.ok(postService.getMyLikes(postNo, accountId));
	}
}
