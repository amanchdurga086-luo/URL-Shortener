package com.aman.URLShorten.util;

import java.security.SecureRandom;

/**
 * Generates fixed-length Base62 short codes.
 */
public final class ShortCodeGenerator {

	private static final String BASE62_CHARACTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
	private static final int SHORT_CODE_LENGTH = 6;
	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	private ShortCodeGenerator() {
	}

	public static String generate() {
		StringBuilder shortCode = new StringBuilder(SHORT_CODE_LENGTH);

		for (int index = 0; index < SHORT_CODE_LENGTH; index++) {
			shortCode.append(BASE62_CHARACTERS.charAt(SECURE_RANDOM.nextInt(BASE62_CHARACTERS.length())));
		}

		return shortCode.toString();
	}
}
