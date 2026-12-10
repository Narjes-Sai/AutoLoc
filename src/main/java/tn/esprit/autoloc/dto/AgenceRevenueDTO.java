package tn.esprit.autoloc.dto;

import java.math.BigDecimal;

public record AgenceRevenueDTO(
        Long idAgence,
        String nomAgence,
        BigDecimal chiffreAffaires
) {}

