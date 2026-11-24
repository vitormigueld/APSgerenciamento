
package sgos.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;
import sgos.model.OrdemServico;
import sgos.model.StatusOrdem;
import sgos.repository.OrdemServicoRepository;

@Controller
@RequestMapping("/ordens")
public class OrdemServicoController {

    private final OrdemServicoRepository ordemRepository;

    public OrdemServicoController(OrdemServicoRepository ordemRepository) {
        this.ordemRepository = ordemRepository;
    }

    @GetMapping
    public String listarOrdens(HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }

        model.addAttribute("ordens", ordemRepository.findAll());
        return "index";
    }

    @GetMapping("/nova")
    public String exibirFormularioNovaOrdem(HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }

        model.addAttribute("ordem", new OrdemServico());
        model.addAttribute("statuses", StatusOrdem.values());
        return "nova-os";
    }

    @PostMapping
    public String salvarOrdem(@ModelAttribute("ordem") OrdemServico ordem, HttpSession session) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }

        if (ordem.getNumeroOs() == null || ordem.getNumeroOs().isBlank()) {
            long proximoNumero = ordemRepository.count() + 126;
            ordem.setNumeroOs(String.format("#%05d", proximoNumero));
        }

        if (ordem.getStatus() == null) {
            ordem.setStatus(StatusOrdem.PENDENTE);
        }

        ordemRepository.save(ordem);
        return "redirect:/";
    }
}