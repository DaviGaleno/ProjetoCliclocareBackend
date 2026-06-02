package com.ciclocare.service;

import com.ciclocare.dto.response.AnaliseResponse;
import com.ciclocare.repository.CicloMenstrualRepository;
import com.ciclocare.repository.RegistroSintomaRepository;
import com.ciclocare.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.ciclocare.entity.CicloMenstrual;
import com.ciclocare.entity.RegistroSintoma;
import com.ciclocare.entity.Usuario;
import com.ciclocare.enums.FaseCiclo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnaliseService {

    private final UsuarioRepository usuarioRepository;
    private final RegistroSintomaRepository registroSintomaRepository;
    private final CicloMenstrualRepository cicloMenstrualRepository;

    public AnaliseResponse gerarAnalise(String email) {

        Usuario usuario = usuarioRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Usuário não encontrado")
                );

        List<RegistroSintoma> registros =
                registroSintomaRepository.findByUsuario(usuario);

        CicloMenstrual ciclo = cicloMenstrualRepository
                .findUltimoByUsuario(usuario)
                .orElseThrow(() ->
                        new RuntimeException("Nenhum ciclo encontrado")
                );

        long diasProximoCiclo = ChronoUnit.DAYS.between(
                LocalDate.now(),
                ciclo.getProximaPrevisao()
        );

        String faseAtual;


        long diasDesdeInicio = ChronoUnit.DAYS.between(
                ciclo.getUltimaMenstruacao(),
                LocalDate.now()
        );

        int diaCiclo = (int) (diasDesdeInicio % ciclo.getDuracaoCiclo()) + 1;

        FaseCiclo fase;

        if (diaCiclo <= ciclo.getDuracaoMenstruacao()) {
            fase = FaseCiclo.MENSTRUAL;
        } else if (diaCiclo < (ciclo.getDuracaoCiclo() - 14)) {
            fase = FaseCiclo.FOLICULAR;
        } else if (diaCiclo == (ciclo.getDuracaoCiclo() - 14)) {
            fase = FaseCiclo.OVULACAO;
        } else {
            fase = FaseCiclo.LUTEA;
        }

        faseAtual = fase.name();



        String humorPredominante =
                buscarMaisFrequente(registros, "HUMOR");

        String sintomaMaisFrequente =
                buscarMaisFrequente(registros, "SINTOMAS");

        String libidoPredominante =
                buscarMaisFrequente(registros, "SEXO_LIBIDO");

        String secrecaoPredominante =
                buscarMaisFrequente(registros, "SECRECAO");

        return AnaliseResponse.builder()
                .faseAtual(faseAtual)
                .diasProximoCiclo(diasProximoCiclo)
                .humorPredominante(humorPredominante)
                .sintomaMaisFrequente(sintomaMaisFrequente)
                .libidoPredominante(libidoPredominante)
                .secrecaoPredominante(secrecaoPredominante)
                .build();
    }

    private String buscarMaisFrequente(
            List<RegistroSintoma> registros,
            String categoria
    ) {
        return registros.stream()
                .filter(r -> categoria.equals(r.getCategoria()))
                .collect(Collectors.groupingBy(
                        RegistroSintoma::getDescricao,
                        Collectors.counting()
                ))
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Sem registros");
    }
}
