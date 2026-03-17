package com.example.backend.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend.dto.BeneficioRequest;
import com.example.backend.entity.Beneficio;
import com.example.backend.repository.BeneficioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BeneficioService {

    private final BeneficioRepository repository;

    public List<Beneficio> findAll() {
        return repository.findAll();
    }

    public Beneficio findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Benefício não encontrado: " + id));
    }

    @Transactional
    public Beneficio create(BeneficioRequest req) {
        var beneficio = new Beneficio();
        beneficio.setNome(req.getNome());
        beneficio.setDescricao(req.getDescricao());
        beneficio.setValor(req.getValor());
        beneficio.setAtivo(req.getAtivo() != null ? req.getAtivo() : true);
        return repository.save(beneficio);
    }

    @Transactional
    public Beneficio update(Long id, BeneficioRequest req) {
        var beneficio = findById(id);
        beneficio.setNome(req.getNome());
        beneficio.setDescricao(req.getDescricao());
        beneficio.setValor(req.getValor());
        if (req.getAtivo() != null) {
            beneficio.setAtivo(req.getAtivo());
        }
        return repository.save(beneficio);
    }

    @Transactional
    public void delete(Long id) {
        var beneficio = findById(id);
        repository.delete(beneficio);
    }

    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        if (fromId.equals(toId)) {
            throw new IllegalArgumentException("Origem e destino devem ser diferentes");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor da transferência deve ser positivo");
        }

        Long primeiro = Math.min(fromId, toId);
        Long segundo = Math.max(fromId, toId);

        var beneficio1 = repository.findByIdWithLock(primeiro)
                .orElseThrow(() -> new IllegalArgumentException("Benefício não encontrado: " + primeiro));
        var beneficio2 = repository.findByIdWithLock(segundo)
                .orElseThrow(() -> new IllegalArgumentException("Benefício não encontrado: " + segundo));

        var origem = fromId.equals(primeiro) ? beneficio1 : beneficio2;
        var destino = fromId.equals(primeiro) ? beneficio2 : beneficio1;

        if (origem.getValor().compareTo(amount) < 0) {
            throw new IllegalStateException("Saldo insuficiente no benefício de origem");
        }

        origem.setValor(origem.getValor().subtract(amount));
        destino.setValor(destino.getValor().add(amount));

        repository.save(origem);
        repository.save(destino);
    }
}
