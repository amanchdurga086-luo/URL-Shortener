package com.aman.URLShorten.dto;

public record ApiErrorResponse(int status, String error, String message) {
}
