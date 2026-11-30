package com.hemobit.hemobit.estoque.negocio.aplicacao;

import com.hemobit.hemobit.estoque.negocio.dominio.TipoHemocomponente;
import com.hemobit.hemobit.compartilhado.negocio.dominio.TipoSanguineo;

import java.time.LocalDate;

public class HemocomponenteRequestDTO {

    private String codigo;
    private TipoSanguineo tipoSanguineo;
    private TipoHemocomponente tipo;
    private double quantidade;
    private LocalDate dataProducao;
    private LocalDate dataValidade;
    private Long doacaoId;
    private Long localizacaoAtualId;

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public TipoSanguineo getTipoSanguineo() {
        return tipoSanguineo;
    }

    public void setTipoSanguineo(TipoSanguineo tipoSanguineo) {
        this.tipoSanguineo = tipoSanguineo;
    }

    public TipoHemocomponente getTipo() {
        return tipo;
    }

    public void setTipo(TipoHemocomponente tipo) {
        this.tipo = tipo;
    }

    public double getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(double quantidade) {
        this.quantidade = quantidade;
    }

    public LocalDate getDataProducao() {
        return dataProducao;
    }

    public void setDataProducao(LocalDate dataProducao) {
        this.dataProducao = dataProducao;
    }

    public LocalDate getDataValidade() {
        return dataValidade;
    }

    public void setDataValidade(LocalDate dataValidade) {
        this.dataValidade = dataValidade;
    }

    public Long getDoacaoId() {
        return doacaoId;
    }

    public void setDoacaoId(Long doacaoId) {
        this.doacaoId = doacaoId;
    }

    public Long getLocalizacaoAtualId() {
        return localizacaoAtualId;
    }

    public void setLocalizacaoAtualId(Long localizacaoAtualId) {
        this.localizacaoAtualId = localizacaoAtualId;
    }
}