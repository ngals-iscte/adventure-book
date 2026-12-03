package com.pictet.tech.adventure_book.model.dto.response;

import java.util.List;

public record SectionViewDTO(Integer number, String text, List<OptionViewDTO> options) {}
