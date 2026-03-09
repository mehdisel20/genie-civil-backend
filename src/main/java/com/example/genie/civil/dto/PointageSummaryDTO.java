package com.example.genie.civil.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PointageSummaryDTO {
    private Long idUtilisateur;
    private Integer totalJournalierMinutes;
    private Integer totalHebdomadaireMinutes;
    private Integer totalMensuelMinutes;
}
