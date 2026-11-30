package com.hemobit.hemobit.captacao.dados;

import com.hemobit.hemobit.captacao.negocio.dominio.Doador;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoadorRepository extends JpaRepository<Doador, Long> {
}