package com.example.backend.dto;

import java.math.BigDecimal;

import com.example.backend.entity.Beneficio;

import lombok.Getter;

@Getter
public class BeneficioResponse {

    private final Long id;
    private final String nome;
    private final String descricao;
    private final BigDecimal valor;
    private final Boolean ativo;
    private final Long version;

    private BeneficioResponse(Beneficio entity) {
        this.id = entity.getId();
        this.nome = entity.getNome();
        this.descricao = entity.getDescricao();
        this.valor = entity.getValor();
        this.ativo = entity.getAtivo();
        this.version = entity.getVersion();
    }

    public static BeneficioResponse from(Beneficio entity) {
        return new BeneficioResponse(entity);
    }
}
