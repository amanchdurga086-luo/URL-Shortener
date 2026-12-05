package com.aman.URLShorten.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import com.aman.URLShorten.entity.ShortUrl;
import com.aman.URLShorten.repository.ShortUrlRepository;
import com.aman.URLShorten.util.ShortCodeGenerator;

@ExtendWith(MockitoExtension.class)
class UrlShortenerServiceTest {

	private static final String ORIGINAL_URL = "https://example.com/a-long-url";

	@Mock
	private ShortUrlRepository shortUrlRepository;

	@Test
	void reusesExistingMappingForTheSameOriginalUrl() {
		UrlShortenerService service = new UrlShortenerService(shortUrlRepository);
		ShortUrl existingShortUrl = new ShortUrl("aB9x2Q", ORIGINAL_URL, null);
		when(shortUrlRepository.findByOriginalUrl(ORIGINAL_URL)).thenReturn(Optional.of(existingShortUrl));

		ShortUrl result = service.shortenUrl(ORIGINAL_URL);

		assertThat(result).isSameAs(existingShortUrl);
		verify(shortUrlRepository, never()).save(any());
		verify(shortUrlRepository, never()).findByShortCode(any());
	}

	@Test
	void retriesWhenGeneratedShortCodeAlreadyExists() {
		UrlShortenerService service = new UrlShortenerService(shortUrlRepository);
		when(shortUrlRepository.findByOriginalUrl(ORIGINAL_URL)).thenReturn(Optional.empty());
		when(shortUrlRepository.findByShortCode("Taken1"))
				.thenReturn(Optional.of(new ShortUrl("Taken1", "https://example.com/existing", null)));
		when(shortUrlRepository.findByShortCode("aB9x2Q")).thenReturn(Optional.empty());
		when(shortUrlRepository.save(any(ShortUrl.class))).thenAnswer(invocation -> invocation.getArgument(0));

		try (MockedStatic<ShortCodeGenerator> shortCodeGenerator = mockStatic(ShortCodeGenerator.class)) {
			shortCodeGenerator.when(ShortCodeGenerator::generate).thenReturn("Taken1", "aB9x2Q");

			ShortUrl result = service.shortenUrl(ORIGINAL_URL);

			ArgumentCaptor<ShortUrl> savedShortUrl = ArgumentCaptor.forClass(ShortUrl.class);
			verify(shortUrlRepository).save(savedShortUrl.capture());
			assertThat(result.getShortCode()).isEqualTo("aB9x2Q");
			assertThat(savedShortUrl.getValue().getOriginalUrl()).isEqualTo(ORIGINAL_URL);
		}
	}

	@Test
	void resolvesMappingByShortCode() {
		UrlShortenerService service = new UrlShortenerService(shortUrlRepository);
		ShortUrl shortUrl = new ShortUrl("aB9x2Q", ORIGINAL_URL, null);
		when(shortUrlRepository.findByShortCode("aB9x2Q")).thenReturn(Optional.of(shortUrl));

		Optional<ShortUrl> result = service.resolveShortCode("aB9x2Q");

		assertThat(result).containsSame(shortUrl);
	}
}
