package com.hemobit.hemobit.estoque.negocio.aplicacao;

import com.hemobit.hemobit.estoque.negocio.dominio.TipoHemocomponente;

public record TipoHemocomponenteDTO(TipoHemocomponente codigo, String nome, int validadeReferenciaDias) {
    public TipoHemocomponenteDTO(TipoHemocomponente tipo) {
        this(tipo, tipo.getRotulo(), tipo.getValidadeReferenciaDias());
    }
}
