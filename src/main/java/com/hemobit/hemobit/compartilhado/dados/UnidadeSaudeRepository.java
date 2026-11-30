package com.hemobit.hemobit.compartilhado.dados;

import com.hemobit.hemobit.compartilhado.negocio.dominio.UnidadeSaude;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UnidadeSaudeRepository extends JpaRepository<UnidadeSaude, Long> {
}