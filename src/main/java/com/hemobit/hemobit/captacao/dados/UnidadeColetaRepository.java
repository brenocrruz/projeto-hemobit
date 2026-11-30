package com.hemobit.hemobit.captacao.dados;

import com.hemobit.hemobit.captacao.negocio.dominio.UnidadeColeta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UnidadeColetaRepository extends JpaRepository<UnidadeColeta, Long> {
}