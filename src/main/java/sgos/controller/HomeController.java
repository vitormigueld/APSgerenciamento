package sgos.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;
import sgos.model.StatusOrdem;
import sgos.repository.OrdemServicoRepository;

@Controller
public class HomeController {

    private final OrdemServicoRepository ordemRepository;

    public HomeController(OrdemServicoRepository ordemRepository) {
        this.ordemRepository = ordemRepository;
    }

    @GetMapping("/")
    public String index(HttpSession session, Model model) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }

        model.addAttribute("totalOs", ordemRepository.count());
        model.addAttribute("pendentes", ordemRepository.countByStatus(StatusOrdem.PENDENTE));
        model.addAttribute("emProducao", ordemRepository.countByStatus(StatusOrdem.EM_PRODUCAO));
        model.addAttribute("concluidas", ordemRepository.countByStatus(StatusOrdem.CONCLUIDA));
        model.addAttribute("ordens", ordemRepository.findTop10ByOrderByIdDesc());

        return "index";
    }
}