package org.green.doosla.controller;

import java.util.List;
import java.util.Map;

import org.green.doosla.model.Paging;
import org.green.doosla.service.ReportService;
import org.green.doosla.util.DooslaLogger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(originPatterns = "http://*:*", allowCredentials = "true")
@RestController
@RequestMapping("/api/admin")
public class AdminReportController extends DooslaLogger {

	private ReportService reportService;

	public AdminReportController(ReportService reportService) {
		this.reportService = reportService;
	}

	@GetMapping("/reports")
	public ResponseEntity<?> getReportList(
			@RequestParam(defaultValue = "false") boolean isSolve,
			@RequestParam(required = false) String keyword,
			@RequestParam(defaultValue = "title") String searchType,
			@RequestParam(required = false) String targetType,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "1") int page) {
		
		Paging paging = new Paging(size, page);
		logger.info("신고 리스트 조회 요청...");
		Map<String, Object> listData = reportService.getReportList(isSolve, keyword, targetType, searchType, paging);
		return ResponseEntity.ok(listData);
	}

	// 신고 철회
	@DeleteMapping("/reports/return")
	public ResponseEntity<?> revokeReport(@RequestBody List<Long> reportsNo) {
		
		logger.info("신고 철회 요청..");

		int result = reportService.deleteReport(reportsNo);
		if (result > 0) {
			return ResponseEntity.ok("SUCCESS");
		} else {
			return ResponseEntity.badRequest().body("FAILED REVOKE");
		}
	}

	// 신고 확인
	@PutMapping("/reports/{no}")
	public ResponseEntity<?> checkSolve(@PathVariable("no") Long reportNo) {
		int result = reportService.checkSolve(reportNo);
		if (result > 0) {
			return ResponseEntity.ok("SUCCESS");
		} else {
			return ResponseEntity.badRequest().body("FAILED CHECK");
		}
	}
}
