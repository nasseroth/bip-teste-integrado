package com.example.backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.backend.dto.BeneficioRequest;
import com.example.backend.dto.BeneficioResponse;
import com.example.backend.dto.TransferRequest;
import com.example.backend.service.BeneficioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/beneficios")
@CrossOrigin(origins = "*")
@Tag(name = "Benefícios", description = "Gerenciamento e transferência de benefícios")
@RequiredArgsConstructor
public class BeneficioController {

    private final BeneficioService service;

    @GetMapping
    @Operation(summary = "Listar benefícios")
    public List<BeneficioResponse> listar() {
        return service.findAll().stream()
                .map(BeneficioResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar benefício por ID")
    public BeneficioResponse buscarPorId(@PathVariable Long id) {
        return BeneficioResponse.from(service.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar benefício")
    public BeneficioResponse criar(@Valid @RequestBody BeneficioRequest request) {
        return BeneficioResponse.from(service.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar benefício")
    public BeneficioResponse atualizar(@PathVariable Long id, @Valid @RequestBody BeneficioRequest request) {
        return BeneficioResponse.from(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remover benefício")
    public void remover(@PathVariable Long id) {
        service.delete(id);
    }

    @PostMapping("/transfer")
    @Operation(summary = "Transferir valor entre benefícios")
    public Map<String, String> transferir(@Valid @RequestBody TransferRequest request) {
        service.transfer(request.getFromId(), request.getToId(), request.getAmount());
        return Map.of("message", "Transferência realizada com sucesso");
    }
}
