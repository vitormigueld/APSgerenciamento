package sgos.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

import sgos.model.ItemOrdemServico;
import sgos.model.OrdemServico;
import sgos.model.Pagamento;
import sgos.model.Prioridade;
import sgos.model.Servico;
import sgos.model.StatusOrdem;
import sgos.model.TipoAlteracao;
import sgos.repository.ClienteRepository;
import sgos.repository.OrdemServicoRepository;
import sgos.repository.ServicoRepository;
import sgos.service.HistoricoService;

@Controller
@RequestMapping("/ordens")
public class OrdemServicoController {

    private final OrdemServicoRepository ordemRepository;
    private final ClienteRepository clienteRepository;
    private final ServicoRepository servicoRepository;
    private final HistoricoService historicoService;

    public OrdemServicoController(OrdemServicoRepository ordemRepository,
                                  ClienteRepository clienteRepository,
                                  ServicoRepository servicoRepository,
                                  HistoricoService historicoService) {
        this.ordemRepository = ordemRepository;
        this.clienteRepository = clienteRepository;
        this.servicoRepository = servicoRepository;
        this.historicoService = historicoService;
    }

    private void carregarFormularioModel(Model model, OrdemServico ordem) {
        model.addAttribute("ordem", ordem);
        model.addAttribute("clientes", clienteRepository.findAll());
        model.addAttribute("servicos", servicoRepository.findAll());
        model.addAttribute("statuses", StatusOrdem.values());
        model.addAttribute("prioridades", Prioridade.values());
    }


    // 1. Detalhar Ordem (/ordens/{id})
@GetMapping("/{id}")
public String detalharOrdem(@PathVariable Long id,
                             HttpSession session,
                             Model model,
                             RedirectAttributes redirectAttributes) {
    if (session.getAttribute("usuarioLogado") == null) {
        return "redirect:/login";
    }

    OrdemServico ordem = ordemRepository.findById(id).orElse(null);
    if (ordem == null) {
        redirectAttributes.addFlashAttribute("erro", "O.S. não encontrada.");
        return "redirect:/ordens";
    }

    model.addAttribute("ordem", ordem);
    return "Ordens/detalhes";
}

// 2. Tela de Edição (/ordens/{id}/editar)
@GetMapping("/{id}/editar")
public String editarOrdemForm(@PathVariable Long id,
                              HttpSession session,
                              Model model,
                              RedirectAttributes redirectAttributes) {
    if (session.getAttribute("usuarioLogado") == null) {
        return "redirect:/login";
    }

    OrdemServico ordem = ordemRepository.findById(id).orElse(null);
    if (ordem == null) {
        redirectAttributes.addFlashAttribute("erro", "O.S. não encontrada.");
        return "redirect:/ordens";
    }

    carregarFormularioModel(model, ordem);
    return "nova-os"; // ou "Ordens/editar", se tiver um template separado
}

// 3. Excluir Ordem (/ordens/{id}/excluir)
@GetMapping("/{id}/excluir")
public String excluirOrdem(@PathVariable Long id,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
    if (session.getAttribute("usuarioLogado") == null) {
        return "redirect:/login";
    }

    OrdemServico ordem = ordemRepository.findById(id).orElse(null);
    if (ordem == null) {
        redirectAttributes.addFlashAttribute("erro", "O.S. não encontrada.");
        return "redirect:/ordens";
    }

    ordemRepository.delete(ordem);
    redirectAttributes.addFlashAttribute("mensagem", "Ordem de serviço excluída com sucesso!");
    return "redirect:/ordens";
}

   

   

    @GetMapping("/nova")
    public String novaOrdemForm(Model model, HttpSession session) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }

        OrdemServico ordem = new OrdemServico();
        ordem.setStatus(StatusOrdem.PENDENTE);
        ordem.setPrioridade(Prioridade.NORMAL);

        carregarFormularioModel(model, ordem);
        // Troque "nova-os" caso o arquivo HTML em templates/ tenha outro nome
        return "nova-os";
    }

    @GetMapping
 public String listarOrdens(Model model, HttpSession session) {
    if (session.getAttribute("usuarioLogado") == null) {
        return "redirect:/login";
    }

    model.addAttribute("ordens", ordemRepository.findAll());
      return "Ordens/lista"; // Confira se existe src/main/resources/templates/Ordens/lista.html
  }
    

    @PostMapping("/{id}/finalizar")
    public String finalizar(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }

        OrdemServico os = ordemRepository.findById(id).orElse(null);

        if (os == null) {
            redirectAttributes.addFlashAttribute("erro", "O.S. não encontrada.");
            return "redirect:/ordens";
        }

        try {
            StatusOrdem statusAnterior = os.getStatus();
            os.finalizar();
            ordemRepository.save(os);

            historicoService.registrar(
                    os,
                    TipoAlteracao.STATUS,
                    statusAnterior,
                    os.getStatus(),
                    "Ordem de serviço " + os.getNumeroOs() + " finalizada."
            );

            redirectAttributes.addFlashAttribute("sucesso", "O.S. finalizada com sucesso!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/ordens";
    }

    @GetMapping("/relatorio")
public String relatorioGeral(Model model, HttpSession session) {
    if (session.getAttribute("usuarioLogado") == null) {
        return "redirect:/login";
    }

    var ordens = ordemRepository.findAll();

    List<OrdemServico> ordensValidas = ordens.stream()
            .filter(o -> o.getStatus() != StatusOrdem.CANCELADA)
            .toList();

    long totalOrdens = ordens.size();
    long concluidas = ordens.stream().filter(o -> o.getStatus() == StatusOrdem.CONCLUIDA).count();
    long pendentes = ordens.stream().filter(o -> o.getStatus() != StatusOrdem.CONCLUIDA && o.getStatus() != StatusOrdem.CANCELADA).count();
    long canceladas = ordens.stream().filter(o -> o.getStatus() == StatusOrdem.CANCELADA).count();

    BigDecimal faturamentoTotal = ordensValidas.stream()
            .map(o -> o.getValorTotal() != null ? o.getValorTotal() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

    // Opção A: somando o valorPago das ordens válidas
    BigDecimal totalRecebido = ordensValidas.stream()
            .map(o -> o.getValorPago() != null ? o.getValorPago() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

    // Opção B: buscando direto da tabela de pagamentos (se injetar PagamentoRepository)
    // BigDecimal totalRecebido = pagamentoRepository.somarTotalRecebido();

    BigDecimal totalPendente = faturamentoTotal.subtract(totalRecebido);
    if (totalPendente.compareTo(BigDecimal.ZERO) < 0) {
        totalPendente = BigDecimal.ZERO;
    }

    model.addAttribute("ordens", ordens);
    model.addAttribute("totalClientes", clienteRepository.count());
    model.addAttribute("totalOrdens", totalOrdens);
    model.addAttribute("concluidas", concluidas);
    model.addAttribute("pendentes", pendentes);
    model.addAttribute("canceladas", canceladas);
    model.addAttribute("faturamentoTotal", faturamentoTotal);
    model.addAttribute("totalRecebido", totalRecebido);
    model.addAttribute("totalPendente", totalPendente);

    return "Ordens/relatorio";
}

    @PostMapping
    public String salvarOrdem(@ModelAttribute("ordem") OrdemServico ordem,
                              @RequestParam Long servicoId,
                              @RequestParam(defaultValue = "1") Integer quantidade,
                              @RequestParam(required = false) BigDecimal valorPagoInicial,
                              HttpSession session,
                              Model model) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }

        if (ordem.getCliente() == null || ordem.getCliente().getId() == null) {
            carregarFormularioModel(model, ordem);
            model.addAttribute("erro", "Selecione um cliente válido.");
            return "nova-os";
        }

        Servico servicoSelecionado = servicoRepository.findById(servicoId).orElse(null);
        if (servicoSelecionado == null) {
            carregarFormularioModel(model, ordem);
            model.addAttribute("erro", "Selecione um serviço válido.");
            return "nova-os";
        }

        int qtdValidada = (quantidade != null && quantidade > 0) ? quantidade : 1;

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

        if (ordem.getServico() == null || ordem.getServico().isBlank()) {
            ordem.setServico(servicoSelecionado.getNome());
        }

        ItemOrdemServico item = new ItemOrdemServico(servicoSelecionado, qtdValidada);
        ordem.adicionarItem(item);

        if (valorPagoInicial != null && valorPagoInicial.compareTo(BigDecimal.ZERO) > 0) {
            Pagamento pagamento = new Pagamento(valorPagoInicial, "PIX");
            ordem.adicionarPagamento(pagamento);
        }

        OrdemServico salva = ordemRepository.save(ordem);

        historicoService.registrar(
                salva,
                TipoAlteracao.CRIACAO,
                null,
                salva.getStatus(),
                "Ordem de serviço " + salva.getNumeroOs() + " criada com prioridade " + salva.getPrioridade() + "."
        );

        return "redirect:/ordens";
    }
}