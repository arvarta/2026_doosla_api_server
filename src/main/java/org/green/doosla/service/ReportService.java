package org.green.doosla.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.green.doosla.model.Paging;
import org.green.doosla.model.Report;
import org.green.doosla.repository.ReportRepository;
import org.springframework.stereotype.Service;

@Service
public class ReportService {

	private ReportRepository reportRepository;

	public ReportService(ReportRepository reportRepository) {
		this.reportRepository = reportRepository;
	}

	// 신고합니다
	public int doReport(Report report) {
		return reportRepository.doReport(report);
	}

	// 신고 철회합니다(관리자 권한 신고 삭제하는)
	public int deleteReport(List<Long> reportsNo) {
		return reportRepository.deleteReport(reportsNo);

	}

	// 신고 리스트 및 카운트 통합 조회
	public Map<String, Object> getReportList(boolean isSolve, String keyword, String targetType, String searchType,
			Paging paging) {
		Map<String, Object> result = new HashMap<String, Object>();
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		int totalCount = 0;

		// 1. 검색어가 없는 경우 (기본 목록 조회)
		if (keyword == null || keyword.trim().isEmpty()) {
			switch (targetType) {
			case "post":
				list = reportRepository.getPostReports(isSolve, paging);
				totalCount = reportRepository.getPostReportsCounts(isSolve);
				break;
			case "comment":
				list = reportRepository.getCommentReports(isSolve, paging);
				totalCount = reportRepository.getCommentReportsCounts(isSolve);
				break;
			case "user":
				list = reportRepository.getUserReports(isSolve, paging);
				totalCount = reportRepository.getUserReportsCounts(isSolve);
				break;
			}
		}
		// 2. 검색어가 있는 경우 (조건별 검색 조회)
		else {
			switch (targetType) {
			case "post":

				if ("nick".equals(searchType)) {
					list = reportRepository.searchPostReportsByNick(keyword, isSolve, paging);
					totalCount = reportRepository.getPostCountsByNick(keyword, isSolve);
				} else if ("name".equals(searchType)) {
					list = reportRepository.searchPostReportsByName(keyword, isSolve, paging);
					totalCount = reportRepository.getPostCountsByName(keyword, isSolve);
				} else if ("title".equals(searchType)) {
					list = reportRepository.searchPostReportsByTitle(keyword, isSolve, paging);
					totalCount = reportRepository.getPostCountsByTitle(keyword, isSolve);
				} else if ("content".equals(searchType)) {
					list = reportRepository.searchPostReportsByContent(keyword, isSolve, paging);
					totalCount = reportRepository.getPostCountsByContent(keyword, isSolve);
				}
				break;
			
			case "comment":
				if ("nick".equals(searchType)) {
					list = reportRepository.searchCommentReportsByNick(keyword, isSolve, paging);
					totalCount = reportRepository.getCommentCountsByNick(keyword, isSolve);
				} else if ("name".equals(searchType)) {
					list = reportRepository.searchCommentReportsByName(keyword, isSolve, paging);
					totalCount = reportRepository.getCommentCountsByName(keyword, isSolve);
				} else if ("content".equals(searchType)) {
					list = reportRepository.searchCommentReportsByContent(keyword, isSolve, paging);
					totalCount = reportRepository.getCommentCountsByContent(keyword, isSolve);
				}
				break;
			
			case "user":
				if ("nick".equals(searchType)) {
					list = reportRepository.searchUserReportsByNick(keyword, isSolve, paging);
					totalCount = reportRepository.getUserCountsByNick(keyword, isSolve);
				} else if ("name".equals(searchType)) {
					list = reportRepository.searchUserReportsByName(keyword, isSolve, paging);
					totalCount = reportRepository.getUserCountsByName(keyword, isSolve);
				}
				break;
			}
		}

		result.put("list", list);
		result.put("totalCount", totalCount);
		return result;
	}

	// 신고 해결 여부 체크
	public int checkSolve(Long reportNo) {
		return reportRepository.checkSolve(reportNo);
	}

}
