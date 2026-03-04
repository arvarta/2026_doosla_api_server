package org.green.doosla.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.green.doosla.model.Paging;
import org.green.doosla.model.QnaPost;
import org.green.doosla.repository.FileRepository;
import org.green.doosla.repository.QnaRepository;
import org.springframework.stereotype.Service;

@Service
public class QnaService {

	private QnaRepository qnaRepository;
	private NotificationService notificationService;
	private FileRepository fileRepository;

	public QnaService(QnaRepository qnaRepository, NotificationService notificationService,
			FileRepository fileRepository) {
		this.qnaRepository = qnaRepository;
		this.notificationService = notificationService;
		this.fileRepository = fileRepository;
	}

	// 문의 유형 추가 서비스
	public int addInquiryType(String typeName) {
		return qnaRepository.addType(typeName);
	}

	// 문의 유형 수정 서비스
	public int updateInquiryType(String newTitle, String oldTitle) {
		return qnaRepository.updateTypeTitle(newTitle, oldTitle);
	}

	// 문의 유형 삭제 서비스
	public int deleteInquiryType(String typeName) {
		return qnaRepository.deleteType(typeName);
	}

	// 문의 유형 조회 서비스
	public List<Map<String, String>> lookupInquiryType(String typeName) {
		return qnaRepository.lookupType(typeName);
	}

	// 문의 게시글 작성 서비스
	public Long writeQuestionPost(QnaPost qnaPost) {
		return qnaRepository.writeQuestionPost(qnaPost);
	}

	// 특정 사용자 문의 목록 조회 서비스
	public Map<String, Object> getQuestionListByAccountId(String accountId, Paging paging) {
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("qnaPostList", qnaRepository.getQuestionListByAccountId(accountId, paging));
		result.put("totalCount", qnaRepository.getCountByAccountId(accountId));
		return result;
	}

	// 상세 조회
	public Map<String, Object> getQnaPostDetail(Long qnaNo) {
		Map<String, Object> result = new HashMap<>();
		result.put("qnaPost", qnaRepository.getQnaPostDetail(qnaNo));
		result.put("files", fileRepository.getFilesForQna(qnaNo));
		return result;
	}

	// 문의 글 리스트 조회
	public Map<String, Object> getQnaList(Paging paging, boolean isAnswered, String keyword, String typeTitle,
			String searchType) {
		int totalCount = qnaRepository.getQnaListCount(isAnswered, typeTitle, keyword, searchType);

		List<Map<String, String>> list = qnaRepository.getQnaList(paging, isAnswered, typeTitle, keyword, searchType);

		Map<String, Object> result = new HashMap<>();
		result.put("list", list);
		result.put("totalCount", totalCount);
		return result;
	}

	// 관리자 답변
	public int writeAnswerPost(QnaPost qnaPost) {
		qnaPost.setAccountId(qnaRepository.getQnaIdByNo(qnaPost.getQnaNo()));

		notificationService.send(qnaPost.getAccountId(), "QNA", qnaPost.getQnaNo(), qnaPost.getAContent());

		return qnaRepository.writeAnswerPost(qnaPost);
	}

	// 문의글 수정
	public int updateQuestionPost(QnaPost qnaPost) {
		return qnaRepository.updateQuestionPost(qnaPost);
	}

	// 답변글 수정
	public int updateAnswerPost(QnaPost qnaPost) {
		return qnaRepository.updateAnswerPost(qnaPost);
	}

}