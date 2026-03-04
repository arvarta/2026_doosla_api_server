package org.green.doosla.repository;

import java.util.List;
import java.util.Map;

import org.green.doosla.config.DooslaRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class NotificationRepository {

	private final JdbcTemplate jdbcTemplate;
	private DooslaRowMapper dooslaRowMapper;

	public NotificationRepository(JdbcTemplate jdbcTemplate, DooslaRowMapper dooslaRowMapper) {
		this.jdbcTemplate = jdbcTemplate;
		this.dooslaRowMapper = dooslaRowMapper;
	}

	// 1. 알림 생성 (INSERT)
	public void insertNotification(String recipientId, String type, Long targetNo, String content) {
		String sql = "INSERT INTO notifications (recipient_id, noti_type, target_no,content) VALUES (?, ?, ? ,?)";
		jdbcTemplate.update(sql, recipientId, type, targetNo, content);

	}

	// 2. 알림 목록 조회 (SELECT)
	public List<Map<String, String>> getUnreadNotifications(String recipientId) {
		String sql = "SELECT * FROM notifications WHERE recipient_id = ? ORDER BY created_at DESC";

		return jdbcTemplate.query(sql, dooslaRowMapper, recipientId);
	}

	// 3. 안 읽은 알림이 있는지 확인 (빨간 불 표시용 - 존재 여부만 체크)
	public boolean hasUnread(String recipientId) {
		String sql = "SELECT EXISTS(SELECT 1 FROM notifications WHERE recipient_id = ?)";
		return jdbcTemplate.queryForObject(sql, Boolean.class, recipientId);
	}

	public void deleteById(Long notiNo) {
		String sql = "DELETE FROM notifications WHERE noti_no = ?";
		jdbcTemplate.update(sql, notiNo);
	}

	// 전체 삭제 (특정 사용자의 모든 알림 삭제)
	public int deleteAll(String accountId) {
		String sql = "DELETE FROM notifications WHERE recipient_id = ?";
		return jdbcTemplate.update(sql, accountId);
	}

}