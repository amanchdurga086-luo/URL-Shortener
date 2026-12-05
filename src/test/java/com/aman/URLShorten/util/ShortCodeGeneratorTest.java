package com.aman.URLShorten.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ShortCodeGeneratorTest {

	private static final String BASE62_PATTERN = "[a-zA-Z0-9]{6}";

	@Test
	void generatesSixCharacterBase62Codes() {
		for (int attempt = 0; attempt < 1_000; attempt++) {
			String shortCode = ShortCodeGenerator.generate();

			assertThat(shortCode).matches(BASE62_PATTERN);
		}
	}
}
