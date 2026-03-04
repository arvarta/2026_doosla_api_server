package org.green.doosla.service;

import org.green.doosla.util.EmailSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

	@Autowired
	private JavaMailSender mailSender;

	public EmailService(JavaMailSender mailSender) {
		this.mailSender = mailSender;
	}

	public String generateAndSendVerificationEmail(String toEmail) {
		String code = EmailSender.generateCode();

		SimpleMailMessage msg = new SimpleMailMessage();
		msg.setTo(toEmail);
		msg.setSubject("이메일 인증 코드");
		msg.setText("인증번호는 " + code + " 입니다. 5분 내에 입력해주세요.");
		msg.setFrom("stn1005080@gmail.com");

		mailSender.send(msg);
		return code;
	}

	public boolean verifyCode(String inputCode, String storedCode, long timestamp) {
		if (storedCode == null || timestamp == 0) {
			return false;
		}
		long currentTime = System.currentTimeMillis();
		if (currentTime - timestamp > 300000) {
			return false;
		}
		return storedCode.equals(inputCode);
	}
}
