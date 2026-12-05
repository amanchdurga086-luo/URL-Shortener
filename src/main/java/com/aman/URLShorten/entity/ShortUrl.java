package com.aman.URLShorten.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(
		name = "short_urls",
		uniqueConstraints = @UniqueConstraint(name = "uk_short_urls_short_code", columnNames = "short_code")
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShortUrl {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(
			name = "short_code",
			nullable = false,
			length = 10,
			columnDefinition = "VARCHAR(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin"
	)
	private String shortCode;

	@Column(name = "original_url", nullable = false, columnDefinition = "TEXT")
	private String originalUrl;

	@Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "DATETIME(6)")
	private Instant createdAt;

	@Column(name = "expires_at", columnDefinition = "DATETIME(6)")
	private Instant expiresAt;

	public ShortUrl(String shortCode, String originalUrl, Instant expiresAt) {
		this.shortCode = shortCode;
		this.originalUrl = originalUrl;
		this.expiresAt = expiresAt;
	}

	@PrePersist
	void setCreatedAt() {
		if (createdAt == null) {
			createdAt = Instant.now();
		}
	}
}
