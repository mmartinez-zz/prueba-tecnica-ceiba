package com.btg.pactual.fondos.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Fund {
    private Long id;
    private String name;
    private BigDecimal minimumAmount;
    private FundCategory category;
}
