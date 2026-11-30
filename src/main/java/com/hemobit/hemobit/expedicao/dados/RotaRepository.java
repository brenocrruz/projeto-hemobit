package com.hemobit.hemobit.expedicao.dados;

import com.hemobit.hemobit.expedicao.negocio.dominio.Rota;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RotaRepository extends JpaRepository<Rota, Long> {
}