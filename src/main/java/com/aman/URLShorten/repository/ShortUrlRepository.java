package com.aman.URLShorten.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aman.URLShorten.entity.ShortUrl;

public interface ShortUrlRepository extends JpaRepository<ShortUrl, Long> {

	Optional<ShortUrl> findByShortCode(String shortCode);

	Optional<ShortUrl> findByOriginalUrl(String originalUrl);
}
