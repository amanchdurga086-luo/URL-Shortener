package com.aman.URLShorten.dto;

import java.net.URI;
import java.net.URISyntaxException;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;

public record ShortenRequest(
		@NotBlank(message = "Original URL is required.") String originalUrl
) {

	@AssertTrue(message = "Invalid URL provided. Please enter a valid HTTP or HTTPS URL.")
	public boolean isValidHttpUrl() {
		if (originalUrl == null || originalUrl.isBlank()) {
			return false;
		}

		try {
			URI url = new URI(originalUrl);
			return ("http".equalsIgnoreCase(url.getScheme()) || "https".equalsIgnoreCase(url.getScheme()))
					&& url.getHost() != null;
		} catch (URISyntaxException exception) {
			return false;
		}
	}
}
