package com.hemobit.hemobit.estoque.negocio.aplicacao;

import com.hemobit.hemobit.estoque.negocio.dominio.Hemocomponente;
import com.hemobit.hemobit.estoque.negocio.dominio.StatusHemocomponente;
import com.hemobit.hemobit.estoque.negocio.dominio.TipoHemocomponente;
import com.hemobit.hemobit.compartilhado.negocio.dominio.TipoSanguineo;

import java.time.LocalDate;

public class HemocomponenteResponseDTO {

    private Long id;
    private String codigo;
    private TipoSanguineo tipoSanguineo;
    private TipoHemocomponente tipo;
    private double quantidade;
    private LocalDate dataProducao;
    private LocalDate dataValidade;
    private StatusHemocomponente status;
    private Long doacaoId;
    private Long localizacaoAtualId;

    public HemocomponenteResponseDTO(Hemocomponente hemocomponente) {
        this.id = hemocomponente.getId();
        this.codigo = hemocomponente.getCodigo();
        this.tipoSanguineo = hemocomponente.getTipoSanguineo();
        this.tipo = hemocomponente.getTipo();
        this.quantidade = hemocomponente.getQuantidade();
        this.dataProducao = hemocomponente.getDataProducao();
        this.dataValidade = hemocomponente.getDataValidade();
        this.status = hemocomponente.getStatus();
        this.doacaoId = hemocomponente.getDoacao() != null ? hemocomponente.getDoacao().getId() : null;
        this.localizacaoAtualId = hemocomponente.getLocalizacaoAtual() != null
                ? hemocomponente.getLocalizacaoAtual().getId() : null;
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public TipoSanguineo getTipoSanguineo() {
        return tipoSanguineo;
    }

    public TipoHemocomponente getTipo() {
        return tipo;
    }

    public double getQuantidade() {
        return quantidade;
    }

    public LocalDate getDataProducao() {
        return dataProducao;
    }

    public LocalDate getDataValidade() {
        return dataValidade;
    }

    public StatusHemocomponente getStatus() {
        return status;
    }

    public Long getDoacaoId() {
        return doacaoId;
    }

    public Long getLocalizacaoAtualId() {
        return localizacaoAtualId;
    }
}