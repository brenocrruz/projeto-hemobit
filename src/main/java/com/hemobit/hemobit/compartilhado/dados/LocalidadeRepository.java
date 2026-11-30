package com.hemobit.hemobit.compartilhado.dados;

import com.hemobit.hemobit.compartilhado.negocio.dominio.Localidade;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LocalidadeRepository extends JpaRepository<Localidade, Long> {
}