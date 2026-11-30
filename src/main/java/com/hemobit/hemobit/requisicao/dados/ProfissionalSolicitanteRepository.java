package com.hemobit.hemobit.requisicao.dados;

import com.hemobit.hemobit.requisicao.negocio.dominio.ProfissionalSolicitante;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfissionalSolicitanteRepository
        extends JpaRepository<ProfissionalSolicitante, Long> {

    boolean existsByCrmMatricula(String crmMatricula);
}