package com.ciclocare.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnaliseResponse {

    private String faseAtual;
    private Long diasProximoCiclo;
    private String humorPredominante;
    private String sintomaMaisFrequente;
    private String libidoPredominante;
    private String secrecaoPredominante;
}