package org.green.doosla.controller;

import java.util.List;
import java.util.Map;

import org.green.doosla.service.NotificationService;
import org.green.doosla.util.DooslaLogger;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@CrossOrigin(originPatterns = "http://*:*", allowCredentials = "true")
@RestController
@RequestMapping("/api/notifications")
public class NotificationController extends DooslaLogger {

	private final NotificationService notificationService;

	public NotificationController(NotificationService notificationService) {
		this.notificationService = notificationService;
	}

	/**
	 * 1. 실시간 알림 구독 (SSE) 프론트엔드 예시: new
	 * EventSource("/api/notifications/subscribe?accountId=user123");
	 */
	@GetMapping(value = "/subscribe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	public SseEmitter subscribe(@RequestParam String accountId) {
		// 프론트에서 쿼리 파라미터로 보낸 accountId를 직접 사용
		return notificationService.subscribe(accountId);
	}

	/**
	 * 2. 안 읽은 알림 존재 여부 확인 (빨간 불) GET
	 * /api/notifications/unread-check?accountId=user123
	 */
	@GetMapping("/unread-check")
	public ResponseEntity<Boolean> checkUnread(@RequestParam String accountId) {
		boolean hasUnread = notificationService.checkUnread(accountId);
		return ResponseEntity.ok(hasUnread);
	}

	/**
	 * 3. 알림 목록 전체 조회 GET /api/notifications/list?accountId=user123
	 */
	@GetMapping("/list")
	public ResponseEntity<List<Map<String, String>>> getNotificationList(@RequestParam String accountId) {
		// 1. 해당 사용자의 안 읽은 알림 목록 가져오기
		List<Map<String, String>> list = notificationService.getUnreadList(accountId);

		// 2. 목록을 불러왔다면, '읽음' 상태로 일괄 업데이트 (선택 사항)
		// 만약 리스트를 보자마자 빨간 점을 없애고 싶다면 여기서 처리합니다.
		// notificationService.markAsReadByRecipient(accountId);

		return ResponseEntity.ok(list);
	}

	/**
	 * 알림 단일 삭제 JSON Body: { "notiNo": 1 }
	 */
	@DeleteMapping("/{no}")
	public ResponseEntity<String> deleteNotification(@PathVariable("no") Long notiNo) {
		// JSON에서 notiNo를 꺼냄 (숫자는 기본적으로 Integer로 넘어옴)
		notificationService.deleteNotification(notiNo);
		return ResponseEntity.ok("SUCCESS");
	}

	/**
	 * 알림 전체 삭제 JSON Body: { "accountId": "user123" }
	 */
	@DeleteMapping("/all")
	public ResponseEntity<String> deleteAll(@RequestParam String accountId) {
		int result = notificationService.deleteAllNotifications(accountId);
		if (result > 0) {
			return ResponseEntity.ok("SUCCESS");
		} else {
			return ResponseEntity.ok("NO NOTI");
		}

	}

}