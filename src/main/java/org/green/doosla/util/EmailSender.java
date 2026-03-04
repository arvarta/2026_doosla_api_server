package org.green.doosla.util;

import java.security.SecureRandom;

public class EmailSender {
	private static final String CHARCTERS = "0123456789";
	private static final int CODE_LENGTH = 6;
	private static final SecureRandom random = new SecureRandom();

	public static String generateCode() {
		StringBuilder code = new StringBuilder(CODE_LENGTH);
		for (int i = 0; i < CODE_LENGTH; i++) {
			code.append(CHARCTERS.charAt(random.nextInt(CHARCTERS.length())));
		}
		return code.toString();
	}
}
