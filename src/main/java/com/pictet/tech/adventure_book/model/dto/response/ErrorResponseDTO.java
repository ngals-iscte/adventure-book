package com.pictet.tech.adventure_book.model.dto.response;

import java.util.List;

public record ErrorResponseDTO(Integer status, String message, List<String> details) {}
