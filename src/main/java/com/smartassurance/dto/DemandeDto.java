package com.smartassurance.dto;

import com.smartassurance.entity.enums.TypeRemboursement;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class DemandeDto {
    private Long clientId;
    private BigDecimal montant;
    private TypeRemboursement type;
    private LocalDate dateDemande;
    private LocalDate dateSoin;
    private String description;
}