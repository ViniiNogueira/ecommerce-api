package com.vinicius.ecommerce.exception;

import java.time.Instant;

public record ErrorResponse(Instant timestamp, int status, Object mensagem, String path) {}
