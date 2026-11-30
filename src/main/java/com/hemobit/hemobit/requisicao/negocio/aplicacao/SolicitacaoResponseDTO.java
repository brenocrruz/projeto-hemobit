package com.hemobit.hemobit.requisicao.negocio.aplicacao;

import com.hemobit.hemobit.requisicao.negocio.dominio.Prioridade;
import com.hemobit.hemobit.requisicao.negocio.dominio.Solicitacao;
import com.hemobit.hemobit.requisicao.negocio.dominio.StatusSolicitacao;
import com.hemobit.hemobit.estoque.negocio.dominio.TipoHemocomponente;
import com.hemobit.hemobit.compartilhado.negocio.dominio.TipoSanguineo;

import java.time.LocalDateTime;

public class SolicitacaoResponseDTO {
    private Long id;
    private Long unidadeSaudeId;
    private String unidadeSaudeNome;
    private TipoHemocomponente tipoHemocomponente;
    private TipoSanguineo tipoSanguineo;
    private double quantidade;
    private Prioridade prioridade;
    private StatusSolicitacao status;
    private LocalDateTime dataHora;
    private LocalDateTime dataAtendimento;

    public SolicitacaoResponseDTO(Solicitacao s) {
        this.id = s.getId();
        this.unidadeSaudeId = s.getUnidadeSaude() != null ? s.getUnidadeSaude().getId() : null;
        this.unidadeSaudeNome = s.getUnidadeSaude() != null ? s.getUnidadeSaude().getNome() : null;
        this.tipoHemocomponente = s.getTipoHemocomponente();
        this.tipoSanguineo = s.getTipoSanguineo();
        this.quantidade = s.getQuantidade();
        this.prioridade = s.getPrioridade();
        this.status = s.getStatus();
        this.dataHora = s.getDataHora();
        this.dataAtendimento = s.getDataAtendimento();
    }

    public Long getId() {
        return id;
    }

    public Long getUnidadeSaudeId() {
        return unidadeSaudeId;
    }

    public String getUnidadeSaudeNome() {
        return unidadeSaudeNome;
    }

    public TipoHemocomponente getTipoHemocomponente() {
        return tipoHemocomponente;
    }

    public TipoSanguineo getTipoSanguineo() {
        return tipoSanguineo;
    }

    public double getQuantidade() {
        return quantidade;
    }

    public Prioridade getPrioridade() {
        return prioridade;
    }

    public StatusSolicitacao getStatus() {
        return status;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public LocalDateTime getDataAtendimento() {
        return dataAtendimento;
    }
}
