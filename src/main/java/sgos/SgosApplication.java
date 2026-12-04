package sgos;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import sgos.model.Cliente;
import sgos.model.OrdemServico;
import sgos.model.Prioridade;
import sgos.model.StatusOrdem;
import sgos.repository.ClienteRepository;
import sgos.repository.OrdemServicoRepository;
import sgos.service.OrdemServicoService;


@SpringBootApplication
public class SgosApplication {

	public static void main(String[] args) {
		SpringApplication.run(SgosApplication.class, args);
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	CommandLineRunner carregarDadosIniciais(
			final ClienteRepository clienteRepository,
			final OrdemServicoRepository osRepository,
			final OrdemServicoService osService) {
		return args -> {

			// Clientes e O.S. de exemplo (somente com o banco vazio).
			if (clienteRepository.count() == 0 && osRepository.count() == 0) {
				final Cliente c1 = novoCliente("Maria Oliveira", "111.222.333-44", "(83) 99999-0001", "maria@email.com", "Rua A, 100");
				final Cliente c2 = novoCliente("João Santos", "222.333.444-55", "(83) 99999-0002", "joao@email.com", "Rua B, 200");
				final Cliente c3 = novoCliente("Ana Lima", "333.444.555-66", "(83) 99999-0003", "ana@email.com", "Rua C, 300");
				clienteRepository.save(c1);
				clienteRepository.save(c2);
				clienteRepository.save(c3);

				final LocalDate hoje = LocalDate.now();
				criarExemplo(osService, c1, "Impressão de banners", 10, "250.00", "100.00", hoje.plusDays(5), Prioridade.ALTA, StatusOrdem.EM_PRODUCAO);
				criarExemplo(osService, c2, "Encadernação", 3, "90.00", "0.00", hoje.plusDays(7), Prioridade.NORMAL, StatusOrdem.PENDENTE);
				criarExemplo(osService, c3, "Cartões de visita", 500, "180.00", "180.00", hoje.minusDays(2), Prioridade.BAIXA, StatusOrdem.EM_PRODUCAO, StatusOrdem.CONCLUIDA);
				criarExemplo(osService, c1, "Plastificação de documentos", 40, "120.00", "0.00", hoje.minusDays(3), Prioridade.URGENTE, StatusOrdem.PENDENTE);
			}
		};
	}

	private static Cliente novoCliente(String nome, String cpfCnpj, String telefone, String email, String endereco) {
		final Cliente c = new Cliente();
		c.setNome(nome);
		c.setCpfCnpj(cpfCnpj);
		c.setTelefone(telefone);
		c.setEmail(email);
		c.setEndereco(endereco);
		return c;
	}

	/** Cria a O.S. e percorre os status informados, para os exemplos já nascerem com histórico. */
	private static void criarExemplo(OrdemServicoService service, Cliente cliente,
			String servico, int quantidade, String valorTotal, String valorPago, LocalDate prazo,
			Prioridade prioridade, StatusOrdem... percurso) {
		final OrdemServico os = new OrdemServico();
		os.setCliente(cliente);
		os.setServico(servico);
		os.setQuantidade(quantidade);
		os.setValorTotal(new BigDecimal(valorTotal));
		os.setValorPago(new BigDecimal(valorPago));
		os.setPrazo(prazo);
		os.setPrioridade(prioridade);

		// Ajuste os argumentos abaixo conforme os métodos atuais do seu OrdemServicoService
		final OrdemServico salva = service.criar(os);
		for (final StatusOrdem status : percurso) {
			service.alterarStatus(salva.getId(), status, null);
		}
	}
}
