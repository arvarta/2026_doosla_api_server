package org.green.doosla.controller;

import java.util.Map;

import org.green.doosla.model.Account;
import org.green.doosla.service.AccountService;
import org.green.doosla.util.DooslaLogger;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(originPatterns = "http://*:*", allowCredentials = "true")
@RestController
@RequestMapping("/api/profiles")
public class ProfileController extends DooslaLogger {

	private AccountService accountService;
	private PasswordEncoder passwordEncoder;

	public ProfileController(AccountService accountService, PasswordEncoder passwordEncoder) {
		this.accountService = accountService;
		this.passwordEncoder = passwordEncoder;
	}

	// 마이페이지 진입 비밀번호 검사
	@PostMapping("/my")
	public ResponseEntity<?> checkPassword(@RequestBody Account account) {
		Map<String, String> checkAccount = accountService.getAccountByAccountId(account.getAccountId());

		if (checkAccount != null) {
			String encodedPw = checkAccount.get("pw");
			if (!passwordEncoder.matches(account.getPw(), encodedPw)) {
				return ResponseEntity.badRequest().body("WRONG PASSWORD");
			} else {
				checkAccount.remove("pw");
				return ResponseEntity.ok(checkAccount);
			}
		} else {
			return ResponseEntity.badRequest().body("ACCOUNT NOT EXIST");
		}
	}

	@Transactional
	@PutMapping("/my/{id}")
	public ResponseEntity<String> updateMyInfo(@PathVariable("id") String accountId,
			@RequestBody Map<String, String> payload) {

		String pw = payload.get("pw");
		String retry = payload.get("retry");
		String nick = payload.get("nick");

		Map<String, String> current = accountService.getAccountByAccountId(accountId);
		if (current == null) {
			return ResponseEntity.badRequest().body("ACCOUNT NOT EXIST");
		}

		String oldNick = current.get("nick");

		if (pw != null && !pw.isEmpty()) {
			if (!pw.equals(retry)) {
				return ResponseEntity.badRequest().body("MISMATCH PASSWORD");
			}
		}

		if (nick != null && !nick.equals(oldNick) && accountService.getAccountByNick(nick) != null) {
			return ResponseEntity.badRequest().body("NICK ALREADY EXIST");
		}

		int result = accountService.updateAccount(new Account(accountId, pw, nick));

		if (result > 0) {
			return ResponseEntity.ok("SUCCESS");
		} else {
			return ResponseEntity.badRequest().body("FAILED UPDATE");
		}
	}
}
