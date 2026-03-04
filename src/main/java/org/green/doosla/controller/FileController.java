package org.green.doosla.controller;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import javax.activation.MimetypesFileTypeMap;

import org.green.doosla.service.FileService;
import org.green.doosla.util.DooslaLogger;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriUtils;

@RestController
@CrossOrigin(originPatterns = "http://*:*", allowCredentials = "true")
@RequestMapping("/api/files")
public class FileController extends DooslaLogger {

	private final FileService fileService;

	public FileController(FileService fileService) {
		this.fileService = fileService;
	}

	@PostMapping
	@ResponseBody
	public ResponseEntity<?> uploadFile(MultipartFile[] uploadFiles) {
		logger.info("파일 업로드 요청...");
		try {

			if (uploadFiles == null || uploadFiles.length < 0) {
				return ResponseEntity.badRequest().body("NOT EXIST UPLOAD FILE");
			}

			int result = 0;
			Long postNo = fileService.getRecentPostNo();
			for (MultipartFile file : uploadFiles) {
				result += fileService.uploadFile(file, postNo);
			}
			if (result > 0) {
				return ResponseEntity.ok("SUCCESS");

			} else {
				return ResponseEntity.badRequest().body("FAILED UPLOAD FILE");
			}
		} catch (Exception e) {
			return ResponseEntity.badRequest().body("ERROR" + e);
		}
	}

	@GetMapping("/{no}")
	@ResponseBody
	public ResponseEntity<?> getFileMetaData(@PathVariable("no") Long fileNo) {
		try {
			if (fileNo == null || fileNo <= 0) {
				return ResponseEntity.badRequest().body("NOT EXIST FILE ID");
			}
			Map<String, String> fileInfo = fileService.getFileInfoByNo(fileNo);
			if (fileInfo == null) {
				return ResponseEntity.badRequest().body("NOT EXIST FILE");
			}
			return ResponseEntity.ok(fileInfo);
		} catch (Exception e) {
			return ResponseEntity.badRequest().body("ERROR" + e);
		}
	}

	@GetMapping("/{no}/content")
	@ResponseBody
	public ResponseEntity<?> downloadFile(@PathVariable("no") Long fileNo) {

		try {
			if (fileNo == null || fileNo <= 0) {
				return ResponseEntity.badRequest().body("NOT EXIST FILE ID");
			}
			Map<String, Object> downloadResult = fileService.downloadFileByNo(fileNo);

			// Content-Disposition 설정
			String originalFileName = downloadResult.get("originalFileName").toString();

			String encodedFileName = UriUtils.encode(originalFileName, StandardCharsets.UTF_8);
			String contentDisposition = String.format("attachment; filename=\"%s\"; filename*=UTF-8'	'%s",
					encodedFileName, encodedFileName);
			MimetypesFileTypeMap mimeTypesMap = new MimetypesFileTypeMap();
			String mimeType = mimeTypesMap.getContentType(originalFileName);
	
			MediaType contentType = MediaType.parseMediaType(mimeType);
			return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
					.contentType(contentType).body((Resource) downloadResult.get("resource"));
		} catch (Exception e) {
			return ResponseEntity.badRequest().body("ERROR" + e);
		}
	}

	@DeleteMapping("/{no}")
	@ResponseBody
	public ResponseEntity<?> deleteFile(@PathVariable("no") Long fileNo) {
		try {
			if (fileNo == null || fileNo <= 0) {
				return ResponseEntity.badRequest().body("NOT EXIST FILE ID");
			}
			int result = fileService.deleteFile(fileNo);

			if (result > 0) {
				return ResponseEntity.ok("SUCCESS");
			} else {
				return ResponseEntity.badRequest().body("FAILED DELETE FILE");
			}
		} catch (Exception e) {
			return ResponseEntity.badRequest().body("ERROR" + e);
		}
	}

}
