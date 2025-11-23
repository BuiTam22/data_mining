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
public class AssociationRuleDTO {
    private List<UUID> antecedent; // Problems đã giải
    private List<UUID> consequent; // Problems có thể giải tiếp
    private Float support; // Độ hỗ trợ
    private Float confidence; // Độ tin cậy
    private Float lift; // Độ nâng
}

