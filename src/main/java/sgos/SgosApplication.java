package sgos;

import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import sgos.model.Cliente;
import sgos.model.OrdemServico;
import sgos.model.StatusOrdem;
import sgos.repository.ClienteRepository;
import sgos.repository.OrdemServicoRepository;

@SpringBootApplication
public class SgosApplication {

	public static void main(final String[] args) {
		SpringApplication.run(SgosApplication.class, args);
	}

	@Bean
	CommandLineRunner carregarDadosIniciais(
			final OrdemServicoRepository osRepository,
			final ClienteRepository clienteRepository) {
		return args -> {
			if (clienteRepository.count() == 0 && osRepository.count() == 0) {
				final Cliente c1 = new Cliente();
				c1.setNome("Maria Oliveira");
				c1.setCpfCnpj("111.222.333-44");
				c1.setTelefone("(83) 99999-0001");
				c1.setEmail("maria@email.com");
				c1.setEndereco("Rua A, 100");
				clienteRepository.save(c1);

				final Cliente c2 = new Cliente();
				c2.setNome("João Santos");
				c2.setCpfCnpj("222.333.444-55");
				c2.setTelefone("(83) 99999-0002");
				c2.setEmail("joao@email.com");
				c2.setEndereco("Rua B, 200");
				clienteRepository.save(c2);

				final Cliente c3 = new Cliente();
				c3.setNome("Ana Lima");
				c3.setCpfCnpj("333.444.555-66");
				c3.setTelefone("(83) 99999-0003");
				c3.setEmail("ana@email.com");
				c3.setEndereco("Rua C, 300");
				clienteRepository.save(c3);

				final OrdemServico os1 = new OrdemServico();
				os1.setNumeroOs("#00128");
				os1.setCliente(c1);
				os1.setServico("Impressão");
				os1.setPrazo(LocalDate.of(2026, 11, 20));
				os1.setStatus(StatusOrdem.EM_PRODUCAO);

				final OrdemServico os2 = new OrdemServico();
				os2.setNumeroOs("#00127");
				os2.setCliente(c2);
				os2.setServico("Encadernação");
				os2.setPrazo(LocalDate.of(2026, 11, 21));
				os2.setStatus(StatusOrdem.PENDENTE);

				final OrdemServico os3 = new OrdemServico();
				os3.setNumeroOs("#00126");
				os3.setCliente(c3);
				os3.setServico("Cartões");
				os3.setPrazo(LocalDate.of(2026, 11, 18));
				os3.setStatus(StatusOrdem.CONCLUIDA);

				osRepository.save(os1);
				osRepository.save(os2);
				osRepository.save(os3);
			}
		};
	}
}
