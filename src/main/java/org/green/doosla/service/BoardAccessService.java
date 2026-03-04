package org.green.doosla.service;

import java.util.List;
import java.util.Map;

import org.green.doosla.repository.BoardRepository;
import org.springframework.stereotype.Service;

@Service
public class BoardAccessService {

	private final BoardRepository boardRepository;

	public BoardAccessService(BoardRepository boardRepository) {
		this.boardRepository = boardRepository;
	}

	// 가입승인시 접근 권한 설정
	public int giveDefaultBoardAccess(String accountId) {
		int result = 0;
		List<Integer> boardsNo = boardRepository.getPublicBoardNo();
		for (Integer boardNo : boardsNo) {
			result += boardRepository.giveBoardAccess(boardNo, accountId);
		}
		return result;
	}

	// 게시판 접근 권한 설정
		public int updateBoardAccess(boolean isAccess, Integer boardNo, List<String> accountIds) {
			int result = 0;
			if (isAccess) {
				for (String accountId : accountIds) {
					result += boardRepository.giveBoardAccess(boardNo, accountId);
				}
			} else {
				for (String accountId : accountIds) {
					result += boardRepository.deleteBoardAccess(boardNo, accountId);
				}
			}
			return result;
		}

	// 게시판 접근 권한 조회
	public boolean checkBoardAccess(Integer boardNo, String accountId) {
		return boardRepository.checkBoardAccess(boardNo, accountId);
	}

	// 아이디로 보드 허용ㅇㅇ
	public List<Map<String, String>> getBoardAccessByAccountId(String accountId) {
		return boardRepository.getBoardAccessByAccountId(accountId);
	}

}