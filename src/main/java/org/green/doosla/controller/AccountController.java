package org.green.doosla.controller;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.green.doosla.model.Account;
import org.green.doosla.model.Employee;
import org.green.doosla.service.AccountService;
import org.green.doosla.service.EmailService;
import org.green.doosla.util.DooslaLogger;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@CrossOrigin(originPatterns = "http://*:*", allowCredentials = "true")
@RestController
@RequestMapping("/api/accounts")
public class AccountController extends DooslaLogger {

	private final NotificationController notificationController;

	private static final Map<String, String> CODE_STORE = new ConcurrentHashMap<>();
	private static final Map<String, Long> TIME_STORE = new ConcurrentHashMap<>();
	private AccountService accountService;
	private EmailService emailService;
	private PasswordEncoder passwordEncoder;

	private String passwordPattern = "^(?=.*[A-Z])(?=.*[a-z])(?=.*[!@#$*]).*$";
	private String nickPattern = "^[a-zA-Z0-9가-힣]+$";

	public AccountController(AccountService accountService, EmailService emailService, PasswordEncoder passwordEncoder,
			NotificationController notificationController) {
		this.accountService = accountService;
		this.emailService = emailService;
		this.passwordEncoder = passwordEncoder;
		this.notificationController = notificationController;

	}

	// 로그인 요청
	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody Account account, HttpServletRequest request) {
		Map<String, String> checkAccount = accountService.getAccountByAccountId(account.getAccountId());
		String clientIp = request.getRemoteAddr();
		logger.info("로그인요청...IP:{}", clientIp);
		
		// 입력받은 계정이 있으면
		if (checkAccount != null) {
			String encodedPw = checkAccount.get("pw");
			// 비밀번호가 일치 검사
			if (!passwordEncoder.matches(account.getPw(), encodedPw)) {
				return ResponseEntity.badRequest().body("WRONG PASSWORD");
				// 승인 대기 중인 회원이면
			} else if ("0".equals(checkAccount.get("is_access"))) {
				return ResponseEntity.badRequest().body("NOT PERMISSION");
			} else {
				checkAccount.remove("pw");
				return ResponseEntity.ok(checkAccount);
			}
			// 계정이 없으면
		} else {
			return ResponseEntity.badRequest().body("ACCOUNT NOT EXIST");
		}
	}

	// 회원가입 승인 요청
	@PostMapping("/join")
	public ResponseEntity<String> join(@RequestBody Map<String, String> payload) {
		logger.info("회원가입 승인 요청...");
		String accountId = payload.get("accountId");
		String empId = payload.get("empId");
		String pw = payload.get("pw");
		String nick = payload.get("nick");
		String retry = payload.get("retry");
		// retry 검사
		if (!pw.equals(retry)) {
			return ResponseEntity.badRequest().body("MISMATCH PASSWORD");
			// pw 길이 검사
		} else if (!(pw.length() >= 6 && pw.length() <= 20)) {
			return ResponseEntity.badRequest().body("VIOLATE PASSWORD LENGTH");
			// pw 규칙 검사
		} else if (!pw.matches(passwordPattern)) {
			return ResponseEntity.badRequest().body("VIOLATE PASSWORD RULE");
			// nick 길이 검사
		} else if (!(nick.length() >= 2 && nick.length() <= 8)) {
			return ResponseEntity.badRequest().body("VIOLATE NICK LENGTH");
			// nick 규칙 검사
		} else if (!nick.matches(nickPattern)) {
			return ResponseEntity.badRequest().body("VIOLATE NICK RULE");
			// 존재하는 사번인지 검사
		} else if (accountService.getEmployeeByEmpId(empId) == null) {
			return ResponseEntity.badRequest().body("EMPLOYEEID NOT EXIST");
			// 이미 가입한 사번인지 검사
		} else if (accountService.getAccountByEmpId(empId) != null) {
			return ResponseEntity.badRequest().body("ACCOUNT ALREADY EXIST");
			// ID 중복 검사
		} else if (accountService.getAccountByAccountId(accountId) != null) {
			return ResponseEntity.badRequest().body("ACCOUNT ALREADY EXIST");
			// nick 중복 검사
		} else if (accountService.getAccountByNick(nick) != null) {
			return ResponseEntity.badRequest().body("NICK ALREADY EXIST");
		} else {
			Account account = new Account(accountId, empId, pw, nick);
			accountService.requestAccount(account);
			return ResponseEntity.ok("APPROVE REQUEST");
		}
	}

	// 닉네임 중복 체크 API
	@GetMapping("/nick")
	public ResponseEntity<Boolean> checkNick(@RequestParam String nick) {
		logger.info("닉네임 중복 체크...");
		// 닉네임이 존재하면 true(중복됨), 없으면 false(사용가능) 반환
		boolean isDuplicate = accountService.getAccountByNick(nick) != null;
		return ResponseEntity.ok(isDuplicate);
	}

	// 아이디 중복 체크 API
	@GetMapping("/id")
	public ResponseEntity<Boolean> checkAccountId(@RequestParam String accountId) {
		logger.info("아이디 중복 체크...");
		// 닉네임이 존재하면 true(중복됨), 없으면 false(사용가능) 반환
		boolean isDuplicate = accountService.getAccountByAccountId(accountId) != null;
		return ResponseEntity.ok(isDuplicate);
	}

	// 사번으로 아이디 찾기
	@GetMapping("/find-id")
	public ResponseEntity<?> findAccountId(@RequestParam Map<String, String> payload) {
		logger.info("아이디 찾기 요청");
		String empId = payload.get("empId");

		Map<String, String> account = accountService.findAccountIdByEmpId(empId);

		if (account == null || account.isEmpty()) {
			return ResponseEntity.badRequest().body("NO EXIST");
		}

		return ResponseEntity.ok(account);
	}

	@PostMapping("/send")
	public ResponseEntity<String> sendVerificationEmail(@RequestBody Map<String, String> payload) {
		String email = payload.get("email");
		logger.info("비밀번호 재발급 요청... Email: " + email);

		// 1. 이메일 전송
		String code = emailService.generateAndSendVerificationEmail(email);

		// 2. 세션(session)이 아닌 전역 맵(STORE)에 저장
		CODE_STORE.put(email, code);
		TIME_STORE.put(email, System.currentTimeMillis());

		logger.info("Stored Code for " + email + ": " + code);

		return ResponseEntity.ok("SEND EMAIL");
	}

	// 인증 시도
	@PostMapping("/verify")
	public ResponseEntity<?> verifyCode(@RequestBody Map<String, String> payload) {
		logger.info("이메일 인증 시도...");

		String accountId = payload.get("accountId");
		String email = payload.get("email");
		String code = payload.get("code");
		String newPw = payload.get("newPw");

		// 3. 전역 맵에서 이메일을 키(Key)로 코드 조회
		String storedCode = CODE_STORE.get(email);
		Long timeStamp = TIME_STORE.get(email);

		// 4. 코드가 없거나 만료 체크 (예: 5분 = 300000ms)
		if (storedCode == null || timeStamp == null) {
			return ResponseEntity.badRequest().body("인증 시간이 만료되었거나 요청 정보가 없습니다.");
		}

		// 5. 검증 (서비스 로직 호출 or 직접 비교)
		// boolean isVerified = emailService.verifyCode(code, storedCode, timeStamp);
		// 간단 비교 예시:
		boolean isVerified = storedCode.equals(code);

		if (isVerified) {
			// 인증 성공 시 메모리에서 삭제 (재사용 방지)
			CODE_STORE.remove(email);
			TIME_STORE.remove(email);

			Account account = new Account();
			account.setAccountId(accountId);
			account.setPw(newPw);

			Employee employee = new Employee();
			employee.setEmail(email);
			accountService.passwordReset(account, employee);
			return ResponseEntity.ok("SUCCESS");
		}

		return ResponseEntity.badRequest().body("AUTHENTICATION FAILED");
	}
	//로아웃
	@GetMapping("/logout")
	public ResponseEntity<?> logout(HttpSession session) {
		session.invalidate();
		return ResponseEntity.ok("SUCCESS");
	}
}
