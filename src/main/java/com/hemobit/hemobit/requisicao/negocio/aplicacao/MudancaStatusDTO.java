package com.hemobit.hemobit.requisicao.negocio.aplicacao;

import com.hemobit.hemobit.requisicao.negocio.dominio.StatusSolicitacao;

public class MudancaStatusDTO {
    private StatusSolicitacao status;
    private String operador;

    public StatusSolicitacao getStatus() {
        return status;
    }

    public void setStatus(StatusSolicitacao status) {
        this.status = status;
    }

    public String getOperador() {
        return operador;
    }

    public void setOperador(String operador) {
        this.operador = operador;
    }
}
