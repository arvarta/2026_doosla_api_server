package org.green.doosla.service;

import java.util.List;
import java.util.Map;

import org.green.doosla.model.Board;
import org.green.doosla.repository.BoardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BoardService {

	private BoardRepository boardRepository;

	public BoardService(BoardRepository boardRepository) {

		this.boardRepository = boardRepository;
	}

	// 카테고리 가져오기
	public List<Map<String, String>> getAllCategories() {
		return boardRepository.getAllCategories();
	}

	// 자유게시판 생성 서비스
	public int createFreeBoard(String name, Integer categoryNo) {
		return boardRepository.createBoard(name, categoryNo);
	}

	// 공적게시판 생성 서비스
	public Integer createOfficalBoard(String name, Integer categoryNo) {

		return boardRepository.createOfficalBoard(name, categoryNo);

	}

	@Transactional 
	public int createBoardWithPermissions(String name, int categoryNo, List<String> accountIds) {

		
		int newBoardNo = boardRepository.createBoard(name, categoryNo);

		
		if (accountIds != null && !accountIds.isEmpty()) {
			boardRepository.addBoardPermissions(newBoardNo, accountIds);
			return 1;
		}
		return 0;
	}

	// 게시판 수정 서비스
	public int updateBoard(Board board) {
		List<Map<String, String>> currentBoard = boardRepository.getBoardByBoardNo(board.getBoardNo());

		if (currentBoard.isEmpty()) {
			return 0;
		}

		int categoryNo = Integer.parseInt(currentBoard.get(0).get("category_no"));

		if (categoryNo == 3 || categoryNo == 4 || categoryNo == 6) {
			return boardRepository.updateBoard(board);
		} else {
			return 0;

		}
	}

	public int deleteBoard(Integer boardNo) {
		List<Map<String, String>> currentBoard = boardRepository.getBoardByBoardNo(boardNo);
		if (currentBoard.isEmpty()) {
			return 0;
		}

		int categoryNo = Integer.parseInt(currentBoard.get(0).get("category_no"));

		if (categoryNo == 3 || categoryNo == 4 || categoryNo == 6) {
			boardRepository.deleteBoardAccessByBoardNo(boardNo);
			return boardRepository.deleteBoard(boardNo);

		} else {
			return 0;

		}
	}

	// 특정카테고리에 속한 게시판 가져오기
	public List<Map<String, String>> getBoardByCategory(int categoryNo) {
		return boardRepository.getBoardByCategory(categoryNo);
	}

	// 게시판 리스트 전체 가져오기 서비스
	public List<Map<String, String>> getAllBoards() {
		return boardRepository.getAllBoards();
	}

	// 접근 가능한 게시판 가져오기 서비스
	public List<Map<String, String>> getAccessBoards(String accountId) {
		return boardRepository.getAccessBoards(accountId);
	}

	// 카테고리 번호 받기
	public Integer getCategoryNoByPostNo(Long postNo) {
		return boardRepository.getCategoryNoByPostNo(postNo);
	}

	public Integer getBoardNo(Long postNo) {
		return boardRepository.getBoardNoByPostNo(postNo);
	}

	public String getBoardName(Long postNo) {
		return boardRepository.getBoardNameByPostNo(postNo);
	}
}
