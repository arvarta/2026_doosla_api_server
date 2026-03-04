package org.green.doosla.service;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.green.doosla.model.FileDto;
import org.green.doosla.repository.FileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileService {

	@Value("${file.upload-dir}")
	private String fileDir;
	private FileRepository fileRepository;

	public FileService(FileRepository fileRepository) {
		this.fileRepository = fileRepository;
	}

	// 파일 업로드 처리
	public int uploadFile(MultipartFile file, Long postNo) throws IOException {

		// 파일저장
		String originalFileName = file.getOriginalFilename();
		String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
		String filePath = fileDir + File.separator + fileName;

		File dest = new File(filePath);
		if (!dest.getParentFile().exists()) {
			dest.getParentFile().mkdir();
		}
		file.transferTo(dest);

		FileDto f = new FileDto();
		f.setRealName(originalFileName);
		f.setName(fileName);
		f.setCreatedAt(LocalDateTime.now());
		f.setPostNo(postNo);
		return fileRepository.fileInput(f);
	}

	// 문의글 파일 업로드 처리
	public int uploadFileToQna(MultipartFile file, Long qnaNo, boolean isAFile) throws IOException {

		// 파일저장
		String originalFileName = file.getOriginalFilename();
		String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
		String filePath = fileDir + File.separator + fileName;

		File dest = new File(filePath);
		if (!dest.getParentFile().exists()) {
			dest.getParentFile().mkdir();
		}
		file.transferTo(dest);

		FileDto f = new FileDto();
		f.setRealName(originalFileName);
		f.setName(fileName);
		f.setCreatedAt(LocalDateTime.now());
		f.setQnaNo(qnaNo);
		if (isAFile) {
			return fileRepository.fileInputToAnswer(f);
		} else {
			return fileRepository.fileInputToQna(f);
		}
	}

	// 파일 조회
	public List<Map<String, String>> getFiles(Long postNo) {
		return fileRepository.getFiles(postNo);
	}

	// 파일 삭제
	public int deleteFile(Long fileNo) {

		Map<String, String> fileDto = fileRepository.getFileByFileNo(fileNo);
		if (fileDto == null) {
			return 0;
		}

		String filePath = fileDir + File.separator + fileDto.get("name");
		File file = new File(filePath);
		if (!file.exists()) {
			return 0;
		}

		file.delete();

		return fileRepository.fileDelete(fileNo);
	}

	// 파일 다운로드
	public Map<String, Object> downloadFileByNo(Long fileNo) throws MalformedURLException {
		Map<String, String> fileDto = fileRepository.getFileByFileNo(fileNo);

		Map<String, Object> result = new HashMap<>();
		if (fileDto == null) {
			return null;
		}

		String filePath = fileDir + File.separator + fileDto.get("name");
		File file = new File(filePath);

		if (!file.exists()) {
			return null;
		}

		Resource resource = new UrlResource(file.toURI());
		result.put("resource", resource);
		result.put("originalFileName", fileDto.get("real_name"));
		return result;
	}

	// 메타 데이터
	public Map<String, String> getFileInfoByNo(Long fileNo) {
		Map<String, String> fileDto = fileRepository.getFileByFileNo(fileNo);

		if (fileDto == null) {
			return null;
		}

		Map<String, String> fileInfo = new HashMap<>();
		fileInfo.put("fileNo", fileDto.get("file_no"));
		fileInfo.put("name", fileDto.get("name"));
		fileInfo.put("createdAt", fileDto.get("created_at"));
		fileInfo.put("postNo", fileDto.get("post_no"));
		return fileInfo;
	}

	// 포스트 번호 가져와서 넣기
	public Long getRecentPostNo() {
		return fileRepository.getRecentPostNo();
	}

}
