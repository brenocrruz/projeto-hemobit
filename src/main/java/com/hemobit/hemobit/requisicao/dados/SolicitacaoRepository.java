package com.hemobit.hemobit.requisicao.dados;

import com.hemobit.hemobit.requisicao.negocio.dominio.Solicitacao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitacaoRepository extends JpaRepository<Solicitacao, Long> {
}