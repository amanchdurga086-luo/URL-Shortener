package com.aman.URLShorten.exception;

public class ShortUrlNotFoundException extends RuntimeException {

	public ShortUrlNotFoundException() {
		super("No URL mapping found for the provided short code.");
	}
}
