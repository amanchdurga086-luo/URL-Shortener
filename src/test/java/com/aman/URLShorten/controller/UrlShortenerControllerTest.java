package com.aman.URLShorten.controller;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.aman.URLShorten.entity.ShortUrl;
import com.aman.URLShorten.exception.ApiExceptionHandler;
import com.aman.URLShorten.service.UrlShortenerService;

@ExtendWith(MockitoExtension.class)
class UrlShortenerControllerTest {

	@Mock
	private UrlShortenerService urlShortenerService;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(new UrlShortenerController(urlShortenerService))
				.setControllerAdvice(new ApiExceptionHandler())
				.build();
	}

	@Test
	void forwardsRootRequestToStaticLandingPage() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().isOk())
				.andExpect(forwardedUrl("/index.html"));
	}

	@Test
	void shortensAValidUrl() throws Exception {
		ShortUrl shortUrl = new ShortUrl("aB9x2Q", "https://example.com/a-long-url", null);
		when(urlShortenerService.shortenUrl("https://example.com/a-long-url")).thenReturn(shortUrl);

		mockMvc.perform(post("/shorten")
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"originalUrl\":\"https://example.com/a-long-url\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.shortCode").value("aB9x2Q"))
				.andExpect(jsonPath("$.shortUrl").value(endsWith("/aB9x2Q")))
				.andExpect(jsonPath("$.originalUrl").value("https://example.com/a-long-url"));
	}

	@Test
	void rejectsAnInvalidUrl() throws Exception {
		mockMvc.perform(post("/shorten")
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"originalUrl\":\"not-a-url\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.message").value("Invalid URL provided. Please enter a valid HTTP or HTTPS URL."));
	}

	@Test
	void rejectsMalformedRequestJson() throws Exception {
		mockMvc.perform(post("/shorten")
					.contentType(MediaType.APPLICATION_JSON)
					.content("{invalid-json"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400));
	}

	@Test
	void redirectsAnActiveShortUrl() throws Exception {
		when(urlShortenerService.resolveShortCode("aB9x2Q"))
				.thenReturn(Optional.of(new ShortUrl("aB9x2Q", "https://example.com/a-long-url", null)));

		mockMvc.perform(get("/aB9x2Q"))
				.andExpect(status().isFound())
				.andExpect(header().string("Location", "https://example.com/a-long-url"));
	}

	@Test
	void returnsNotFoundForMissingOrExpiredShortUrls() throws Exception {
		when(urlShortenerService.resolveShortCode("mis123")).thenReturn(Optional.empty());
		when(urlShortenerService.resolveShortCode("exp123"))
				.thenReturn(Optional.of(new ShortUrl("exp123", "https://example.com/expired", Instant.now().minusSeconds(1))));

		mockMvc.perform(get("/mis123").accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404));
		mockMvc.perform(get("/exp123").accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void rendersThe404PageForBrowserRequests() throws Exception {
		when(urlShortenerService.resolveShortCode("mis123")).thenReturn(Optional.empty());

		mockMvc.perform(get("/mis123").accept(MediaType.TEXT_HTML))
				.andExpect(status().isNotFound())
				.andExpect(forwardedUrl("/404.html"));
	}
}
