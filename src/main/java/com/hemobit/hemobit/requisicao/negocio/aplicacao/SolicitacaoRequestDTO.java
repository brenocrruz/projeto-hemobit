package com.hemobit.hemobit.requisicao.negocio.aplicacao;

import com.hemobit.hemobit.requisicao.negocio.dominio.Prioridade;
import com.hemobit.hemobit.estoque.negocio.dominio.TipoHemocomponente;
import com.hemobit.hemobit.compartilhado.negocio.dominio.TipoSanguineo;

public class SolicitacaoRequestDTO {
    private Long unidadeSaudeId;
    private TipoHemocomponente tipoHemocomponente;
    private TipoSanguineo tipoSanguineo;
    private double quantidade;
    private Prioridade prioridade;

    public Long getUnidadeSaudeId() {
        return unidadeSaudeId;
    }

    public void setUnidadeSaudeId(Long unidadeSaudeId) {
        this.unidadeSaudeId = unidadeSaudeId;
    }

    public TipoHemocomponente getTipoHemocomponente() {
        return tipoHemocomponente;
    }

    public void setTipoHemocomponente(TipoHemocomponente tipoHemocomponente) {
        this.tipoHemocomponente = tipoHemocomponente;
    }

    public TipoSanguineo getTipoSanguineo() {
        return tipoSanguineo;
    }

    public void setTipoSanguineo(TipoSanguineo tipoSanguineo) {
        this.tipoSanguineo = tipoSanguineo;
    }

    public double getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(double quantidade) {
        this.quantidade = quantidade;
    }

    public Prioridade getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(Prioridade prioridade) {
        this.prioridade = prioridade;
    }
}
