package sgos.controller;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;

import sgos.model.OrdemServico;
import sgos.model.Prioridade;
import sgos.model.StatusOrdem;
import sgos.model.TipoAlteracao;
import sgos.repository.ClienteRepository;
import sgos.repository.OrdemServicoRepository;
import sgos.service.HistoricoService;

@Controller
@RequestMapping("/ordens")
public class OrdemServicoController {

    private final OrdemServicoRepository ordemRepository;
    private final ClienteRepository clienteRepository;
    private final HistoricoService historicoService;

    public OrdemServicoController(OrdemServicoRepository ordemRepository,
                                  ClienteRepository clienteRepository,
                                  HistoricoService historicoService) {
        this.ordemRepository = ordemRepository;
        this.clienteRepository = clienteRepository;
        this.historicoService = historicoService;
    }

    @GetMapping("/nova")
    public String novaOrdemForm(Model model) {
        OrdemServico ordem = new OrdemServico();
        ordem.setStatus(StatusOrdem.PENDENTE);
        ordem.setPrioridade(Prioridade.NORMAL);

        model.addAttribute("ordem", ordem);
        model.addAttribute("clientes", clienteRepository.findAll());
        model.addAttribute("statuses", StatusOrdem.values());
        model.addAttribute("prioridades", Prioridade.values());
        return "nova-os";
    }

    @GetMapping
    public String listarOrdens(Model model, HttpSession session) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }

        model.addAttribute("ordens", ordemRepository.findAll());
        return "ordens/lista";
    }

    @PostMapping
    public String salvarOrdem(@ModelAttribute("ordem") OrdemServico ordem,
                              HttpSession session,
                              Model model) {
        Object usuarioSessao = session.getAttribute("usuarioLogado");
        if (usuarioSessao == null) {
            return "redirect:/login";
        }

        if (ordem.getCliente() == null || ordem.getCliente().getId() == null) {
            model.addAttribute("clientes", clienteRepository.findAll());
            model.addAttribute("statuses", StatusOrdem.values());
            model.addAttribute("prioridades", Prioridade.values());
            model.addAttribute("erro", "Selecione um cliente válido.");
            return "nova-os";
        }

        if (ordem.getNumeroOs() == null || ordem.getNumeroOs().isBlank()) {
            long proximoNumero = ordemRepository.count() + 126;
            ordem.setNumeroOs(String.format("#%05d", proximoNumero));
        }

        if (ordem.getStatus() == null) {
            ordem.setStatus(StatusOrdem.PENDENTE);
        }

        if (ordem.getPrioridade() == null) {
            ordem.setPrioridade(Prioridade.NORMAL);
        }

        if (ordem.getDataAbertura() == null) {
            ordem.setDataAbertura(LocalDate.now());
        }

        OrdemServico salva = ordemRepository.save(ordem);

        historicoService.registrar(
                salva,
                TipoAlteracao.CRIACAO,
                null,
                salva.getStatus(),
                "Ordem de serviço " + salva.getNumeroOs() + " criada com prioridade " + salva.getPrioridade() + "."
        );

        return "redirect:/";
    }
}