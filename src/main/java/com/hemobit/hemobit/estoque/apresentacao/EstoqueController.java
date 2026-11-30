package com.hemobit.hemobit.estoque.apresentacao;

import com.hemobit.hemobit.estoque.negocio.dominio.StatusHemocomponente;
import com.hemobit.hemobit.estoque.negocio.dominio.TipoHemocomponente;
import com.hemobit.hemobit.compartilhado.negocio.dominio.TipoSanguineo;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class EstoqueController {
    @GetMapping("/estoque")
    public String estoque(Model model) {
        model.addAttribute("paginaAtual", "estoque");
        model.addAttribute("tipos", TipoHemocomponente.values());
        model.addAttribute("tiposSanguineos", TipoSanguineo.values());
        model.addAttribute("statusDisponiveis", StatusHemocomponente.values());
        return "estoque";
    }
}
