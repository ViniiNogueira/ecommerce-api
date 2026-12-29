package com.vinicius.ecommerce.dto.response;

public record TokenResponse(String token, long expiration) {
}
