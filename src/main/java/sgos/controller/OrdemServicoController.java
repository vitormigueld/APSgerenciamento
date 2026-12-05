package sgos.controller;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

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

    @GetMapping("/nova")
    public String novaOrdemForm(Model model) {
        OrdemServico ordem = new OrdemServico();
        ordem.setStatus(StatusOrdem.PENDENTE);
        ordem.setPrioridade(Prioridade.NORMAL);

        carregarFormularioModel(model, ordem);
        return "nova-os";
    }

    @GetMapping
    public String listarOrdens(Model model, HttpSession session) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }

        model.addAttribute("ordens", ordemRepository.findAll());
        return "Ordens/lista";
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

        // Cria o item na tabela itens_ordem_servico e vincula à ordem
        ItemOrdemServico item = new ItemOrdemServico(servicoSelecionado, qtdValidada);
        ordem.adicionarItem(item);

        // Registra pagamento inicial na tabela pagamentos, se informado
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