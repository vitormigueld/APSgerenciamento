package sgos.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sgos.model.Cliente;
import sgos.repository.ClienteRepository;

import java.util.List;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    @Autowired
    private ClienteRepository clienteRepository;

    // 1. Listagem e Pesquisa de Clientes
    @GetMapping
    public String listar(@RequestParam(required = false) String busca, Model model) {
        List<Cliente> clientes;
        if (busca != null && !busca.isBlank()) {
            clientes = clienteRepository.findByNomeContainingIgnoreCase(busca);
        } else {
            clientes = clienteRepository.findAll();
        }
        model.addAttribute("clientes", clientes);
        model.addAttribute("busca", busca);
        return "clientes/lista";
    }

    // 2. Tela de Cadastro
    @GetMapping("/novo")
    public String novoForm(Model model) {
        model.addAttribute("cliente", new Cliente());
        return "clientes/form";
    }

    // 3. Salvar (Cadastro e Edição)
    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Cliente cliente, RedirectAttributes attr) {
        clienteRepository.save(cliente);
        attr.addFlashAttribute("mensagem", "Cliente salvo com sucesso!");
        return "redirect:/clientes";
    }

    // 4. Consulta / Detalhamento
    @GetMapping("/{id}")
    public String detalhar(@PathVariable Long id, Model model) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cliente inválido: " + id));
        model.addAttribute("cliente", cliente);
        return "clientes/detalhes";
    }

    // 5. Tela de Edição
    @GetMapping("/editar/{id}")
    public String editarForm(@PathVariable Long id, Model model) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cliente inválido: " + id));
        model.addAttribute("cliente", cliente);
        return "clientes/form";
    }

    // 6. Exclusão com regra de negócio (não exclui se tiver O.S. vinculada)
    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes attr) {
        Cliente cliente = clienteRepository.findById(id).orElse(null);
        if (cliente != null) {
            if (!cliente.getOrdensServico().isEmpty()) {
                attr.addFlashAttribute("erro", "Não é possível excluir cliente com Ordens de Serviço vinculadas.");
            } else {
                clienteRepository.delete(cliente);
                attr.addFlashAttribute("mensagem", "Cliente excluído com sucesso!");
            }
        }
        return "redirect:/clientes";
    }
}
