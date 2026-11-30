package com.hemobit.hemobit.captacao.dados;

import com.hemobit.hemobit.captacao.negocio.dominio.Doacao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoacaoRepository extends JpaRepository<Doacao, Long> {
}