package com.btg.pactual.fondos.infrastructure.repository;

import com.btg.pactual.fondos.domain.model.Fund;
import com.btg.pactual.fondos.domain.model.FundCategory;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class FundRepository {
    
    private final Map<Long, Fund> funds = new ConcurrentHashMap<>();
    
    public FundRepository() {
        initializeDefaultFunds();
    }
    
    private void initializeDefaultFunds() {
        funds.put(1L, Fund.builder()
                .id(1L)
                .name("FPV_BTG_PACTUAL_RECAUDADORA")
                .minimumAmount(new BigDecimal("75000"))
                .category(FundCategory.FPV)
                .build());
        
        funds.put(2L, Fund.builder()
                .id(2L)
                .name("FPV_BTG_PACTUAL_ECOPETROL")
                .minimumAmount(new BigDecimal("125000"))
                .category(FundCategory.FPV)
                .build());
        
        funds.put(3L, Fund.builder()
                .id(3L)
                .name("DEUDAPRIVADA")
                .minimumAmount(new BigDecimal("50000"))
                .category(FundCategory.FIC)
                .build());
        
        funds.put(4L, Fund.builder()
                .id(4L)
                .name("FDO-ACCIONES")
                .minimumAmount(new BigDecimal("250000"))
                .category(FundCategory.FIC)
                .build());
        
        funds.put(5L, Fund.builder()
                .id(5L)
                .name("FPV_BTG_PACTUAL_DINAMICA")
                .minimumAmount(new BigDecimal("100000"))
                .category(FundCategory.FPV)
                .build());
    }
    
    public Optional<Fund> findById(Long id) {
        return Optional.ofNullable(funds.get(id));
    }
    
    public List<Fund> findAll() {
        return new ArrayList<>(funds.values());
    }
    
    public Fund save(Fund fund) {
        funds.put(fund.getId(), fund);
        return fund;
    }
}
