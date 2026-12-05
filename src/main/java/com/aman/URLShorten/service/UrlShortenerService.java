package com.aman.URLShorten.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aman.URLShorten.entity.ShortUrl;
import com.aman.URLShorten.repository.ShortUrlRepository;
import com.aman.URLShorten.util.ShortCodeGenerator;

@Service
public class UrlShortenerService {

	private final ShortUrlRepository shortUrlRepository;

	public UrlShortenerService(ShortUrlRepository shortUrlRepository) {
		this.shortUrlRepository = shortUrlRepository;
	}

	@Transactional
	public ShortUrl shortenUrl(String originalUrl) {
		Optional<ShortUrl> existingShortUrl = shortUrlRepository.findByOriginalUrl(originalUrl);
		if (existingShortUrl.isPresent()) {
			return existingShortUrl.get();
		}

		String shortCode;
		do {
			shortCode = ShortCodeGenerator.generate();
		} while (shortUrlRepository.findByShortCode(shortCode).isPresent());

		return shortUrlRepository.save(new ShortUrl(shortCode, originalUrl, null));
	}

	@Transactional(readOnly = true)
	public Optional<ShortUrl> resolveShortCode(String shortCode) {
		return shortUrlRepository.findByShortCode(shortCode);
	}
}
