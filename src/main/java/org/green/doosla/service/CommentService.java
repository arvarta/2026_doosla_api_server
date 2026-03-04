package org.green.doosla.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.green.doosla.model.Comment;
import org.green.doosla.model.Paging;
import org.green.doosla.repository.CommentRepository;
import org.green.doosla.repository.PostRepository;
import org.springframework.stereotype.Service;

@Service
public class CommentService {

	private CommentRepository commentRepository;
	private PostRepository postRepository;
	private NotificationService notificationService;

	public CommentService(CommentRepository commentRepository, PostRepository postRepository,
			NotificationService notificationService) {
		this.commentRepository = commentRepository;
		this.postRepository = postRepository;
		this.notificationService = notificationService;
	}

	// 댓글 작성 서비스
	public int addComment(Comment comment) {

		String senderId = comment.getAccountId();
		Long postNo = comment.getPostNo();

		String postAuthorId = postRepository.getAccountIdByPostNo(postNo);

		if (postAuthorId != null && !postAuthorId.equals(senderId)) {
			notificationService.send(postAuthorId, "COMMENT", postNo, comment.getContent());
		}
		return commentRepository.addComment(comment);
	}

	// 댓글 수정 서비스
	public int updateComment(Comment comment) {
		return commentRepository.updateComment(comment);
	}

	// 총 댓글 조회
	public Map<String, Object> getCommentList(boolean isDeleted, String keyword, String searchType, Paging paging) {
		int totalCount = commentRepository.getCommentListCount(isDeleted, keyword, searchType);
		List<Map<String, String>> list = commentRepository.getCommentList(isDeleted, keyword, searchType, paging);

		Map<String, Object> result = new HashMap<>();
		result.put("list", list);
		result.put("totalCount", totalCount);

		return result;
	}

	// 특정 댓글에 답글 작성
	public int addReply(Comment comment) {
		String senderId = comment.getAccountId();
		Long postNo = comment.getPostNo();

		String originalCommentAuthor = commentRepository.getAccountIdByCommentNo(comment.getReplyNo());

		if (originalCommentAuthor != null && !originalCommentAuthor.equals(senderId)) {
			notificationService.send(originalCommentAuthor, "REPLY", postNo, comment.getContent());
		}

		return commentRepository.addReply(comment);
	}

	// 특정 작성자에 대한 댓글 조회(마이페이지 or 관리자)
	public Map<String, Object> getCommentByAccountId(String accountId, Paging paging) {
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("commentList", commentRepository.getCommentByAccountId(accountId, paging));
		result.put("totalCount", commentRepository.getCountByAccountId(accountId));
		return result;
	}

	// 댓글 소프트삭제 서비스 및 복원
	public int deleteComment(Long commentNo) {
		return commentRepository.deleteComment(commentNo);

	}

	// 댓글 복원 서비스
	public int recoveryComment(Long commentNo) {
		return commentRepository.recoveryComment(commentNo);
	}

	// 댓글 하드삭제 서비스
	public int hardDeleteComment(Long commentNo) {
		return commentRepository.hardDeleteComment(commentNo);
	}

}