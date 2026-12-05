package com.aman.URLShorten.controller;

import java.net.URI;
import java.time.Instant;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.aman.URLShorten.dto.ShortenRequest;
import com.aman.URLShorten.dto.ShortenResponse;
import com.aman.URLShorten.entity.ShortUrl;
import com.aman.URLShorten.exception.ShortUrlNotFoundException;
import com.aman.URLShorten.service.UrlShortenerService;

@Controller
public class UrlShortenerController {

	private final UrlShortenerService urlShortenerService;

	public UrlShortenerController(UrlShortenerService urlShortenerService) {
		this.urlShortenerService = urlShortenerService;
	}

	@GetMapping("/")
	public String landingPage() {
		return "forward:/index.html";
	}

	@PostMapping(path = "/shorten", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public ResponseEntity<ShortenResponse> shortenUrl(@Valid @RequestBody ShortenRequest request) {
		ShortUrl shortUrl = urlShortenerService.shortenUrl(request.originalUrl());
		String generatedShortUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
				.path("/{shortCode}")
				.buildAndExpand(shortUrl.getShortCode())
				.toUriString();

		ShortenResponse response = new ShortenResponse(
				shortUrl.getShortCode(),
				generatedShortUrl,
				shortUrl.getOriginalUrl(),
				shortUrl.getCreatedAt(),
				shortUrl.getExpiresAt()
		);
		return ResponseEntity.ok(response);
	}

	@GetMapping("/{shortCode:[a-zA-Z0-9]{6}}")
	public ResponseEntity<Void> redirectToOriginalUrl(@PathVariable String shortCode) {
		ShortUrl shortUrl = urlShortenerService.resolveShortCode(shortCode)
				.filter(this::isActive)
				.orElseThrow(ShortUrlNotFoundException::new);

		return ResponseEntity.status(HttpStatus.FOUND)
				.location(URI.create(shortUrl.getOriginalUrl()))
				.build();
	}

	private boolean isActive(ShortUrl shortUrl) {
		return shortUrl.getExpiresAt() == null || shortUrl.getExpiresAt().isAfter(Instant.now());
	}
}
