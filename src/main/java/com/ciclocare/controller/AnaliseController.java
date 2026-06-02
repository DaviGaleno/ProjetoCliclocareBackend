package com.ciclocare.controller;

import com.ciclocare.dto.response.AnaliseResponse;
import com.ciclocare.service.AnaliseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/analises")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AnaliseController {

    private final AnaliseService analiseService;

    @GetMapping
    public ResponseEntity<AnaliseResponse> buscarAnalise(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                analiseService.gerarAnalise(
                        authentication.getName()
                )
        );
    }
}