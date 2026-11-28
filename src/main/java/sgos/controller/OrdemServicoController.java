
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
import sgos.repository.ClienteRepository;
import sgos.repository.OrdemServicoRepository;


@Controller
@RequestMapping("/ordens")
public class OrdemServicoController {

    private final OrdemServicoRepository ordemRepository;
    private final ClienteRepository clienteRepository;

    public OrdemServicoController(OrdemServicoRepository ordemRepository,
                                  ClienteRepository clienteRepository) {
        this.ordemRepository = ordemRepository;
        this.clienteRepository = clienteRepository;
    }

    @GetMapping("/nova")
    public String novaOrdemForm(Model model) {
        model.addAttribute("ordem", new OrdemServico());
        model.addAttribute("clientes", clienteRepository.findAll());
        model.addAttribute("statuses", StatusOrdem.values());
        return "nova-os"; // confira se existe src/main/resources/templates/nova-os.html
    }

    @GetMapping
    
   public String listarOrdens(Model model, HttpSession session) {
       if (session.getAttribute("usuarioLogado") == null) {
        return "redirect:/login";
    }

    model.addAttribute("ordens", ordemRepository.findAll());
    return "ordens/lista"; // ajuste se o template tiver outro nome ou caminho em templates/
}

    @PostMapping
    public String salvarOrdem(@ModelAttribute("ordem") OrdemServico ordem,
                              HttpSession session,
                              Model model) {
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

        if (ordem.getCliente() == null || ordem.getCliente().getId() == null) {
            model.addAttribute("clientes", clienteRepository.findAll());
            model.addAttribute("statuses", StatusOrdem.values());
            model.addAttribute("erro", "Selecione um cliente válido.");
            return "nova-os";
        }

        ordemRepository.save(ordem);
        return "redirect:/";
    }
}