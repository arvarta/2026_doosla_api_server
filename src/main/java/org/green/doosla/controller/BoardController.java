package org.green.doosla.controller;

import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;

import org.green.doosla.model.Account;
import org.green.doosla.model.Paging;
import org.green.doosla.service.BoardAccessService;
import org.green.doosla.service.BoardService;
import org.green.doosla.service.PostService;
import org.green.doosla.util.DooslaLogger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(originPatterns = "http://*:*", allowCredentials = "true")
@RestController
@RequestMapping("/api/boards")
public class BoardController extends DooslaLogger{

	private BoardService boardService;
	private PostService postService;
	private BoardAccessService boardAccessService;

	public BoardController(BoardService boardService, PostService postService, BoardAccessService boardAccessService) {
		this.boardService = boardService;
		this.postService = postService;
		this.boardAccessService = boardAccessService;
	}

	// 각 게시판 ID에 맞춰 4가지 게시판의 최근글 5개 목록 조회
	@GetMapping("/dashboard")
	public ResponseEntity<Map<String, List<Map<String, String>>>> getDashboardData() {
		logger.info("유저 대시보드 정보 요청...");
		Map<String, List<Map<String, String>>> dashboardData = new Hashtable<String, List<Map<String, String>>>();
		dashboardData.put("notice", postService.recentPostsInDashboard(1)); // 공지
		dashboardData.put("data", postService.recentPostsInDashboard(2)); // 자료
		dashboardData.put("free", postService.recentFreeInDashboard()); // 자유
		dashboardData.put("diet", postService.recentPostsInDashboard(7)); // 식단
		return ResponseEntity.ok(dashboardData);
	}

	// 사이드바의 게시판 목록 전달
	@GetMapping("/side-bar")
	public ResponseEntity<Map<String, List<Map<String, String>>>> getSideBarData(Account account) {
		logger.info("왼쪽 사이드바 정보 요청...");
		Map<String, List<Map<String, String>>> sideBarData = new HashMap<String, List<Map<String, String>>>();
		sideBarData.put("categories", boardService.getAllCategories());
		sideBarData.put("boards", boardService.getAllBoards());
		sideBarData.put("checkBoardAccess", boardAccessService.getBoardAccessByAccountId(account.getAccountId()));
		return ResponseEntity.ok(sideBarData);
	}

	// 해당 번호 게시판의 게시글 목록 조회(페이징)
	@GetMapping("/{no}/posts")
	public ResponseEntity<Map<String, Object>> getPostListData(
			@PathVariable("no") Integer boardNo,
			@RequestParam(required = false) String type, 
			@RequestParam(required = false) String keyword,
			@RequestParam(defaultValue = "1") int page,
			@RequestParam(defaultValue = "10") int size,
			Long postNo
			) {
		
		logger.info(boardNo + "번 게시판의 " + page + "번 페이지 게시글 목록 요청...");
		
		Map<String, Object> postListData = new HashMap<String, Object>();
		Paging paging = new Paging(size, page);
		if (type != null && keyword != null) {
			if ("title".equals(type)) {
				postListData = postService.searchPostInBoardByTitle(boardNo, keyword, paging);
			} else if ("content".equals(type)) {
				postListData = postService.searchPostInBoardByContent(boardNo, keyword, paging);
			} else if ("nick".equals(type)) {
				postListData = postService.searchPostInBoardByNick(boardNo, keyword, paging);
			} else if("name".equals(type)) {
				postListData = postService.searchPostInBoardByName(boardNo, keyword, paging);
			}else {
				postListData = postService.searchPostInBoardAll(boardNo, keyword, paging);
			}
		} else {
			postListData = postService.getPostByBoardNo(boardNo, paging);
		}
		System.out.println(postListData);
		return ResponseEntity.ok(postListData);
	}
}
