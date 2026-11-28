package sgos.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;
import sgos.model.StatusOrdem;
import sgos.repository.ClienteRepository;
import sgos.repository.OrdemServicoRepository;

@Controller
public class HomeController {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private OrdemServicoRepository ordemServicoRepository;

    @GetMapping("/")
public String home(HttpSession session, Model model) {
    if (session.getAttribute("usuarioLogado") == null) {
        return "redirect:/login";
    }

    var todasOrdens = ordemServicoRepository.findAll();

    long totalOs = todasOrdens.size();
    long pendentes = todasOrdens.stream()
            .filter(o -> o.getStatus() == StatusOrdem.PENDENTE)
            .count();
    long emProducao = todasOrdens.stream()
            .filter(o -> o.getStatus() == StatusOrdem.EM_PRODUCAO)
            .count();
    long concluidas = todasOrdens.stream()
            .filter(o -> o.getStatus() == StatusOrdem.CONCLUIDA)
            .count();

    model.addAttribute("totalClientes", clienteRepository.count());
    model.addAttribute("totalOs", totalOs);
    model.addAttribute("pendentes", pendentes);
    model.addAttribute("emProducao", emProducao);
    model.addAttribute("concluidas", concluidas);
    model.addAttribute("ordens", todasOrdens);

    return "index";
}
}