package com.hemobit.hemobit.estoque.negocio.aplicacao;

import com.hemobit.hemobit.compartilhado.negocio.dominio.TipoSanguineo;
import java.time.LocalDateTime;
import java.util.List;

/** Dados mínimos para cadastro e identificação do estoque, sem dados pessoais do doador. */
public record EstoqueOpcoesDTO(List<DoacaoOpcao> doacoes, List<LocalidadeOpcao> localidades) {
    public record DoacaoOpcao(Long id, LocalDateTime dataHora, TipoSanguineo tipoSanguineo) {}
    public record LocalidadeOpcao(Long id, String nome) {}
}
