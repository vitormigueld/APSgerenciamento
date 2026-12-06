package sgos.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import sgos.model.OrdemServico;
import sgos.model.StatusOrdem;
import sgos.model.Usuario;
import sgos.repository.OrdemServicoRepository;
import sgos.repository.UsuarioRepository;

@Controller
public class LoginController {

    private final UsuarioRepository usuarioRepository;
    private final OrdemServicoRepository ordemRepository;

    public LoginController(UsuarioRepository usuarioRepository,
                           OrdemServicoRepository ordemRepository) {
        this.usuarioRepository = usuarioRepository;
        this.ordemRepository = ordemRepository;
    }

    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String autenticar(@RequestParam String email,
                             @RequestParam String senha,
                             HttpSession session,
                             Model model) {
        var usuarioOpt = usuarioRepository.findByEmailAndSenha(email, senha);
        if (usuarioOpt.isEmpty()) {
            model.addAttribute("erro", "E-mail ou senha inválidos.");
            return "login";
        }

        session.setAttribute("usuarioLogado", usuarioOpt.get());
        return "redirect:/inicio";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/inicio")
    public String inicio(Model model, HttpSession session) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }

        List<OrdemServico> todasOrdens = ordemRepository.findAll();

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

        model.addAttribute("totalOs", totalOs);
        model.addAttribute("pendentes", pendentes);
        model.addAttribute("emProducao", emProducao);
        model.addAttribute("concluidas", concluidas);
        model.addAttribute("ordens", todasOrdens);

        return "inicio";
    }

    @GetMapping("/novaAdmin")
    public String novoAdminForm(HttpSession session) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }
        return "cadastro-admin";
    }

    @PostMapping("/novaAdmin")
    public String salvarAdmin(@RequestParam String email,
                              @RequestParam String senha,
                              HttpSession session,
                              Model model) {
        if (session.getAttribute("usuarioLogado") == null) {
            return "redirect:/login";
        }

        String emailLimpo = email.trim();
        if (usuarioRepository.existsByEmail(emailLimpo)) {
            model.addAttribute("erro", "Já existe um usuário com este e-mail.");
            return "cadastro-admin";
        }

        Usuario novoUsuario = new Usuario();
        novoUsuario.setEmail(emailLimpo);
        novoUsuario.setSenha(senha);
        usuarioRepository.save(novoUsuario);

        return "redirect:/inicio";
    }
}