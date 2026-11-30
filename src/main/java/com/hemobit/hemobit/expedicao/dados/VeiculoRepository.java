package com.hemobit.hemobit.expedicao.dados;

import com.hemobit.hemobit.expedicao.negocio.dominio.Veiculo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {
}