package org.green.doosla.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.green.doosla.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
public class NotificationService {

	private final NotificationRepository notificationRepository;

	private final Map<String, SseEmitter> emitters = new ConcurrentHashMap<>();

	public NotificationService(NotificationRepository notificationRepository) {
		this.notificationRepository = notificationRepository;
	}

	public SseEmitter subscribe(String accountId) {

		SseEmitter emitter = new SseEmitter(60L * 1000 * 60);

		emitters.put(accountId, emitter);

		emitter.onCompletion(() -> emitters.remove(accountId));
		emitter.onTimeout(() -> emitters.remove(accountId));
		emitter.onError((e) -> emitters.remove(accountId));

		try {
			emitter.send(SseEmitter.event().name("connect").data("connected!"));
		} catch (IOException e) {
			emitters.remove(accountId);
		}

		return emitter;
	}

	// 알림을 생성하고 실시간으로 전송하는 메서드

	public void send(String recipientId, String type, Long targetNo, String content) {

		notificationRepository.insertNotification(recipientId, type, targetNo, content);

		if (emitters.containsKey(recipientId)) {
			SseEmitter emitter = emitters.get(recipientId);
			try {

				emitter.send(SseEmitter.event().name("notification").data("new_notification"));
			} catch (IOException e) {

				emitters.remove(recipientId);
			}
		}
	}

	// 안 읽은 알림이 있는지 확인 (초기 로드용)

	public boolean checkUnread(String accountId) {
		return notificationRepository.hasUnread(accountId);
	}

	// 알림 목록 가져오기
	public List<Map<String, String>> getUnreadList(String accountId) {
		return notificationRepository.getUnreadNotifications(accountId);
	}

	public void deleteNotification(Long notiNo) {
		notificationRepository.deleteById(notiNo);
	}

	// 전체 삭제 서비스
	public int deleteAllNotifications(String accountId) {
		int result = notificationRepository.deleteAll(accountId);
		if (result > 0) {
			return 1;
		} else {
			return 0;
		}

	}

}