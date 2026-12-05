package com.aman.URLShorten.dto;

import java.time.Instant;

public record ShortenResponse(
		String shortCode,
		String shortUrl,
		String originalUrl,
		Instant createdAt,
		Instant expiresAt
) {
}
