package com.ojmining.analyzer_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FrequentPatternDTO {
    private List<UUID> items; // Danh sách problems
    private Integer frequency; // Số lần xuất hiện
    private Float support; // Độ hỗ trợ (%)
    private String patternType; // SINGLE, PAIR, TRIPLE, etc.
}

