package org.green.doosla;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;
import java.util.Map;

import org.green.doosla.model.Board;
import org.green.doosla.model.Paging;
import org.green.doosla.model.Post;
import org.green.doosla.model.QnaPost;
import org.green.doosla.repository.ReportRepository;
import org.green.doosla.service.AccountService;
import org.green.doosla.service.BoardService;
import org.green.doosla.service.CommentService;
import org.green.doosla.service.PostService;
import org.green.doosla.service.QnaService;
import org.green.doosla.service.ReportService;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
class DooslaApplicationTests {

	@Autowired
	private PostService postService;
	@Autowired
	private AccountService accountService;
	@Autowired
	private BoardService boardService;
	@Autowired
	private QnaService qnaService;
	@Autowired
	private CommentService commentService;
	@Autowired
	private ReportService reportService;
	@Autowired
	private ReportRepository reportRepository;

	private static final Logger logger = LoggerFactory.getLogger(DooslaApplicationTests.class);

//	@Test
//	void getFindRequestAccount() {
//		Paging paging = new Paging(10, 1);
//		Map<String, Object> accessList = accountService.getAccessWaitAccounts(paging);
//		logger.info("승인 대기 유저 조회: {}", accessList);
//	}
//
//	@Test
//	void searchNameTest() {
//		String keyword = "승호";
//		Paging paging = new Paging(10, 1);
//		Map<String, Object> result = accountService.searchUserByName(keyword, paging);
//		logger.info("이름 검색 결과 개수: {}", result.size());
//		logger.info("이름 검색 상세 결과: {}", result);
//	}
//
//	@Test
//	void searchEmpIdTest() {
//		String keyword = "00";
//		Paging paging = new Paging(10, 1);
//		Map<String, Object> result = accountService.searchUserByEmpId(keyword, paging);
//		logger.info("사번 검색 결과 개수: {}", result.size());
//		logger.info("사번 검색 결과: {}", result);
//	}
//
//	@Test
//	void searchDepartmentTest() {
//		String keyword = "개발";
//		Paging paging = new Paging(10, 1);
//		Map<String, Object> result = accountService.searchUserByDepartment(keyword, paging);
//		logger.info("부서명 검색 결과 개수: {}", result.size());
//		logger.info("부서명 검색 결과: {}", result);
//	}
//
//	@Test
//	void searchNickTest() {
//		String keyword = "사원";
//		Paging paging = new Paging(10, 1);
//		Map<String, Object> result = accountService.searchUserByNick(keyword, paging);
//		logger.info("닉네임 검색 결과 개수: {}", result.size());
//		logger.info("닉네임 검색 결과: {}", result);
//	}
//
//	@Test
//	void searchRankTest() {
//		String keyword = "대리";
//		Paging paging = new Paging(10, 1);
//		Map<String, Object> result = accountService.searchUserByRank(keyword, paging);
//		logger.info("직급 검색 결과 개수: {}", result.size());
//		logger.info("직급 검색 결과: {}", result);
//	}
//
//	@Test
//	void userListTest() {
//		Paging paging = new Paging(10, 1);
//		Map<String, Object> result = accountService.getAllAccounts(paging);
//		logger.info("모든 유저 검색 결과 개수: {}", result.size());
//		logger.info("유저 리스트: {}", result);
//	}
//
//	@Test
//	void userbanTest() {
//		String accountId = "dongeon";
//		Paging paging = new Paging(10, 1);
//		int resultBan = accountService.banManagement(accountId, true);
//		assertEquals(1, resultBan);
//		Map<String, Object> bannedList = accountService.getBanAccounts(paging);
//		logger.info("정지 결과: {}, 현재 정지 리스트: {}", resultBan, bannedList);
//		int resultUnban = accountService.banManagement(accountId, false);
//		assertEquals(1, resultUnban);
//		Map<String, Object> unbannedList = accountService.getBanAccounts(paging);
//		logger.info("해제 결과: {}, 현재 해제 리스트: {}", resultUnban, unbannedList);
//	}
//
//	@Test
//	void detailTest() {
//		String accountId = "dongeon";
//		List<Map<String, String>> detailList = accountService.userDetail(accountId);
//		logger.info("유저 상세 정보: {}", detailList);
//	}
//
//	@Test
//	void allCountTest() {
//		Map<String, Object> accountStatus = accountService.countDetail();
//		logger.info("유저 현황 카운트: {}", accountStatus);
//	}
//
//	@Test
//	void boardDeleteTest() {
//		int targetBoardNo = 7;
//		int result = boardService.deleteBoard(targetBoardNo);
//		logger.info("보드 삭제 처리 결과: {}, 삭제된 행 수: {}", (result >= 1 ? "성공" : "실패"), result);
//		logger.info("현재 전체 보드 리스트: {}", boardService.getAllBoards());
//	}
//
//	@Test
//	void updateTest() {
//		Board board = new Board();
//		board.setBoardNo(6);
//		board.setName("서버게시판");
//		int result = boardService.updateBoard(board);
//		logger.info("보드 수정 처리 결과: {}, 수정된 행 수: {}", (result >= 1 ? "성공" : "실패"), result);
//		logger.info("수정 후 전체 보드 리스트: {}", boardService.getAllBoards());
//	}
//
//	@Test
//	@Transactional
//	void writeNotice() {
//		String accountId = "hanh";
//		List<Map<String, String>> adminList = accountService.checkAdmin(accountId);
//		if (adminList.isEmpty()) {
//			logger.warn("관리자 권한 없음: {}", accountId);
//			return;
//		}
//		Post post = new Post();
//		post.setBoardNo(2);
//		post.setTitle("성공했나요?");
//		post.setContent("성공인듯합니다");
//		post.setAccountId(accountId);
//		if (post.getBoardNo() == 1) {
//			int result = postService.writePost(post);
//			logger.info("공지 작성 성공 여부: {}", result);
//		} else {
//			logger.info("공지 작성 실패: 공지 게시판(No.1)이 아님");
//		}
//	}
//
//	@Test
//	void getDeletedPostListTest() {
//		Paging paging = new Paging(10, 1);
//		Map<String, Object> result = postService.getDeletedPostList(paging, "writer", "승호", null);
//		logger.info("삭제된 글 전체 개수: {}", result.get("totalCount"));
//		logger.info("삭제된 게시글 리스트: {}", result.get("deletedList"));
//	}
//
//	@Test
//	void processAccountAccessTest() {
//		String testId = "jangdy";
//		Paging paging = new Paging(10, 1);
//		int approveResult = accountService.accountAccessManagement(testId, true);
//		logger.info("ID: {} 승인 결과: {}, 대기 리스트: {}", testId, approveResult,
//				accountService.getAccessWaitAccounts(paging));
//	}
//
//	@Test
//	void qnaAnswerTest() {
//		QnaPost qnaPost = new QnaPost();
//		qnaPost.setQnaNo(1L);
//		qnaPost.setAccountId("baeksh");
//		qnaPost.setaContent("백차장이 직접 다는 답변입니다.");
//		qnaPost.setAnswered(true);
//		int result = qnaService.writeAnswerPost(qnaPost);
//		logger.info("QNA 답변 작성 결과: {}, 데이터: {}", (result > 0 ? "성공" : "실패"), qnaPost);
//		assertEquals(1, result);
//	}
//
//	@Test
//	void qnalistTest() {
//		Paging p = new Paging(10, 1);
//		Map<String, Object> res = qnaService.getQnaList(p, false, "복지", "", "content", "recent");
//		logger.info("QNA 리스트 총 개수: {}, 데이터: {}", res.get("totalCount"), res.get("list"));
//		assertNotNull(res.get("list"));
//	}
//
//	@Test
//	void commentLisTest() {
//		Paging p = new Paging(10, 1);
//		Map<String, Object> res = commentService.getCommentList(false, "recent", "sm", "nick",p,1);
//		logger.info("댓글 리스트 총 개수: {}, 데이터: {}", res.get("totalCount"), res.get("list"));
//		assertNotNull(res.get("list"));
//	}
//
//	@Test
//	void commentsoftDeleteTest() {
//		long testNo = 100;
//		int result = commentService.deleteComment(testNo);
//		logger.info("댓글 삭제 처리 결과: {}", (result == 1 ? "성공" : "실패"));
//	}
//
//	@Test
//	@Transactional
//	void reportListTest() {
//		Paging paging = new Paging(10, 1);
//		Map<String, Object> result = reportService.getReportList(false, "테스트", "post", "title", paging);
//		logger.info("신고 리스트 조회 결과: {}", result);
//	}
//
//	@Test
//	@Transactional
//	void checkSolveTest() {
//		long reportNo = 7;
//		logger.info("해결 처리 전: {}", reportService.testcode());
//		reportService.checkSolve(reportNo);
//		logger.info("해결 처리 후: {}", reportService.testcode());
//	}
}
