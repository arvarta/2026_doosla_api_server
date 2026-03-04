package org.green.doosla.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.green.doosla.model.Paging;
import org.green.doosla.model.Post;
import org.green.doosla.repository.BoardRepository;
import org.green.doosla.repository.CommentRepository;
import org.green.doosla.repository.FileRepository;
import org.green.doosla.repository.PostRepository;
import org.springframework.stereotype.Service;

@Service
public class PostService {

	private PostRepository postRepository;
	// 게시글에서 댓글을 보려면 댓글 레포지토리를 가지고 와야함
	private CommentRepository commentRepository;
	private BoardRepository boardRepository;
	private FileRepository fileRepository;

	public PostService(PostRepository postRepository, CommentRepository commentRepository,
			BoardRepository boardRepository, FileRepository fileRepository) {
		this.postRepository = postRepository;
		this.commentRepository = commentRepository;
		this.boardRepository = boardRepository;
		this.fileRepository = fileRepository;
	}

	public Long writePost(Post post) {
		return postRepository.writePost(post);
	}

	// 게시글 수정 서비스
	public int updatePost(String title, String content, boolean isCmtable, Long postNo) {
		return postRepository.updatePost(title, content, isCmtable, postNo);
	}

	// 게시글 삭제 서비스(is_deleted = true)
	public int deletePosts(List<Long> postsNo) {
		return postRepository.deletePosts(postsNo);
	}

	// 게시글 복원 서비스(is_deleted = false)
	public int recoveryPost(List<Long> postsNo) {
		return postRepository.recoveryPost(postsNo);
	}

	// 게시글 하드삭제 서비스(is_deleted = true 완전 삭제)
	public int hardDeletePost(List<Long> postsNo) {
		return postRepository.hardDeletePost(postsNo);
	}

	// 게시글 리스트 조회
	public Map<String, Object> getPostList(Paging paging, String type, String keyword, Integer categoryNo,
			boolean isDeleted) {

		int totalCount = postRepository.getPostsListCount(type, keyword, categoryNo, isDeleted);

		List<Map<String, Object>> postList = postRepository.getPostsList(paging, type, keyword, categoryNo, isDeleted);

		Map<String, Object> result = new HashMap<>();
		result.put("postList", postList);
		result.put("totalCount", totalCount);

		return result;
	}

	// 특정 게시판의 게시글 목록과 총 갯수
	public Map<String, Object> getPostByBoardNo(Integer boardNo, Paging paging) {
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("postList", postRepository.getPostByBoardNo(boardNo, paging));
		result.put("totalCount", postRepository.getCountByBoardNo(boardNo));
		return result;
	}

	// 메인보드 게시판 별 게시글 확인 서비스
	public List<Map<String, String>> recentPostsInDashboard(Integer boardNo) {
		return postRepository.recentPostInDashboard(boardNo);
	}

	public List<Map<String, String>> recentFreeInDashboard() {
		return postRepository.recentFreeInDashboard();
	}
	
	// 통합 게시글 제목 검색 결과와 총 갯수
	public Map<String, Object> searchPostByTitle(String title, Paging paging) {
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("searchList", postRepository.searchPostByTitle(title, paging));
		result.put("totalCount", postRepository.searchCountByByTitle(title));
		return result;
	}

	// 통합 게시글 내용 검색 결과와 총 갯수
	public Map<String, Object> searchPostByContent(String content, Paging paging) {
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("searchList", postRepository.searchPostByContent(content, paging));
		result.put("totalCount", postRepository.searchCountByContent(content));
		
		return result;
	}

	// 통합 게시글 닉네임 검색 결과와 총 갯수
	public Map<String, Object> searchPostByNick(String nick, Paging paging) {
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("searchList", postRepository.searchPostByNick(nick, paging));
		result.put("totalCount", postRepository.searchCountByNick(nick));
		
		return result;
	}

	// 통합 게시글 모든 타입 검색 결과와 총 갯수
	public Map<String, Object> searchPostAll(String keyword, Paging paging) {
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("searchList", postRepository.searchPostAll(keyword, paging));
		result.put("totalCount", postRepository.searchCountAll(keyword));
		
		return result;
	}

	// 게시글 검색 서비스(이름으로 검색)
	public Map<String, Object> searchPostByEmployeeName(String name, Paging paging) {
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("searchList", postRepository.searchPostByEmployeeName(name, paging));
		result.put("totalCount", postRepository.getCountByEmployeeName(name));
		
		return result;
	}

	// 특정 게시판 게시글 제목 검색
	public Map<String, Object> searchPostInBoardByTitle(Integer boardNo, String title, Paging paging) {
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("searchList", postRepository.searchPostInBoardByTitle(boardNo, title, paging));
		result.put("totalCount", postRepository.searchCountInBoardByTitle(boardNo, title));
		return result;
	}

	// 특정 게시판 게시글 내용 검색
	public Map<String, Object> searchPostInBoardByContent(Integer boardNo, String content, Paging paging) {
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("searchList", postRepository.searchPostInBoardByContent(boardNo, content, paging));
		result.put("totalCount", postRepository.searchCountInBoardByContent(boardNo, content));
		return result;
	}

	// 특정 게시판 게시글 작성자 검색
		public Map<String, Object> searchPostInBoardByNick(Integer boardNo, String nick, Paging paging) {
			Map<String, Object> result = new HashMap<String, Object>();
			result.put("searchList", postRepository.searchPostInBoardByNick(boardNo, nick, paging));
			result.put("totalCount", postRepository.searchCountInBoardByNick(boardNo, nick));
			return result;
		}
	
	public Map<String, Object> searchPostInBoardByName(Integer boardNo, String name, Paging paging) {
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("searchList", postRepository.searchPostInBoardByname(boardNo, name, paging));
		result.put("totalCount", postRepository.searchCountInBoardByName(boardNo, name));
		return result;
	}

	// 특정 게시판 게시글 통합 검색
	public Map<String, Object> searchPostInBoardAll(Integer boardNo, String keyword, Paging paging) {
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("searchList", postRepository.searchPostInBoardAll(boardNo, keyword, paging));
		result.put("totalCount", postRepository.searchCountInBoardAll(boardNo, keyword));
		return result;
	}

	// 게시글 고정글 지정 서비스
	public int fixPosts(List<Long> postsNo, boolean isFixed) {
		int result = 0;

		System.out.println(postsNo);

		if (isFixed) {
			for (Long postNo : postsNo) {
				result += postRepository.fixPost(postNo);
			}
		} else {
			for (Long postNo : postsNo) {
				result += postRepository.unfixPost(postNo);
			}
		}
		return result;
	}

	// 특정 유저의 게시글 조회(마이페이지)
	public Map<String, Object> getPostByAccountId(String accountId, Paging paging) {
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("postList", postRepository.getPostByAccountId(accountId, paging));
		result.put("totalCount", postRepository.getCountByAccountId(accountId));
		return result;
	}

	// 게시글 상세 보기, 댓글 목록 불러오기
	public Map<String, Object> getPostDetail(Long postNo, String accountId) {
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("post", postRepository.getPostById(postNo, accountId));
		Integer boardNo = boardRepository.getBoardNoByPostNo(postNo);
		result.put("categoryNo", boardRepository.getCategoryNoByPostNo(postNo));
		result.put("categoryName", boardRepository.getCategoryNameByPostNo(postNo));
		result.put("board", boardRepository.getBoardNameByPostNo(postNo));
		result.put("comments", commentRepository.getCommentByPostNo(postNo, accountId));
		result.put("replys", commentRepository.getReplyByPostNo(postNo, accountId));
		result.put("prevNo", boardRepository.findPrevPostNo(boardNo, postNo));
		result.put("nextNo", boardRepository.findNextPostNo(boardNo, postNo));
		result.put("files", fileRepository.getFiles(postNo));
		return result;
	}

	// 삭제된 게시글 상세 보기 , 댓글 목록 불러옥 ㅣ
	public Map<String, Object> getPostByDeleted(Long postNo, String accountId) {
		Map<String, Object> result = new HashMap<>();
		result.put("comments", commentRepository.getCommentByPostNo(postNo, accountId));
		Integer boardNo = boardRepository.getBoardNoByPostNo(postNo);
		result.put("categoryNo", boardRepository.getCategoryNoByPostNo(postNo));
		result.put("categoryName", boardRepository.getCategoryNameByPostNo(postNo));
		result.put("board", boardRepository.getBoardNameByPostNo(postNo));
		result.put("post", postRepository.getPostByDeleted(postNo, accountId));
		result.put("replys", commentRepository.getReplyByPostNo(postNo, accountId));
		result.put("prevNo", boardRepository.findPrevPostNo(boardNo, postNo));
		result.put("nextNo", boardRepository.findNextPostNo(boardNo, postNo));
		result.put("files", fileRepository.getFiles(postNo));
		return result;
	}

	// 해당 게시글 추천 서비스
	public int addLike(Long postNo, String accountId) {
		if (!postRepository.isAlreadyLiked(postNo, accountId)) {
			if (postRepository.addLike(postNo) == 1) {
				return postRepository.addLikesCheck(postNo, accountId);
			} else {
				return 0;
			}
		} else {
			return decreaseLike(postNo, accountId);
		}
	}

	// 해당 게시글 추천 취소
	public int decreaseLike(Long postNo, String accountId) {
		if (postRepository.decreaseLike(postNo) == 1) {
			return postRepository.decreaseLikesCheck(postNo, accountId);
		} else {
			return 0;
		}
	}

	// 게시글 중복 좋아요 확인(연결고리)
	public boolean isAlreadyLiked(Long postNo, String accountId) {
		return postRepository.isAlreadyLiked(postNo, accountId);
	}

	// 게시글 조회수 카운트
	public int addViews(Long postNo) {
		return postRepository.addViews(postNo);
	}

	// 게시글 내추천 여부
	public boolean getMyLikes(Long postNo, String accountId) {
		return postRepository.getMyLikes(postNo, accountId);
	}

}