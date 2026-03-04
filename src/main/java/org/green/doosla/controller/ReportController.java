package org.green.doosla.controller;

import org.green.doosla.model.Report;
import org.green.doosla.service.ReportService;
import org.green.doosla.util.DooslaLogger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(originPatterns = "http://*:*", allowCredentials = "true")
@RestController
@RequestMapping("/api/reports")
public class ReportController extends DooslaLogger{

	private ReportService reportService;

	public ReportController(ReportService reportService) {
		super();
		this.reportService = reportService;
	}

	// 신고
	@PostMapping
	public ResponseEntity<String> doReport(@RequestBody Report report) {

		return reportService.doReport(report) == 1 ? ResponseEntity.ok("SUCCESS")
				: ResponseEntity.badRequest().body("FAILED DO REPORT");
	}
}
