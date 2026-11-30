package com.hemobit.hemobit.captacao.negocio.dominio;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import com.hemobit.hemobit.compartilhado.negocio.dominio.Localidade;

@Entity
@DiscriminatorValue("UNIDADE_COLETA")
public class UnidadeColeta extends Localidade {

    public UnidadeColeta() {
        super();
    }

    public UnidadeColeta(String nome, String endereco, String cidade, String telefone) {
        super(nome, endereco, cidade, telefone);
    }
}