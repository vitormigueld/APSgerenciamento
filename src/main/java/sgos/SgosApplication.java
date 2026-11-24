package sgos;

import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import sgos.model.OrdemServico;
import sgos.model.StatusOrdem;
import sgos.repository.OrdemServicoRepository;

@SpringBootApplication
public class SgosApplication {

	public static void main(final String[] args) {
		SpringApplication.run(SgosApplication.class, args);
	}

	@Bean
    CommandLineRunner carregarDadosIniciais(final OrdemServicoRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                final OrdemServico os1 = new OrdemServico();
                os1.setNumeroOs("#00128");
                os1.setCliente("Maria Oliveira");
                os1.setServico("Impressão");
                os1.setPrazo(LocalDate.of(2026, 11, 20));
                os1.setStatus(StatusOrdem.EM_PRODUCAO);

                final OrdemServico os2 = new OrdemServico();
                os2.setNumeroOs("#00127");
                os2.setCliente("João Santos");
                os2.setServico("Encadernação");
                os2.setPrazo(LocalDate.of(2026, 11, 21));
                os2.setStatus(StatusOrdem.PENDENTE);

                final OrdemServico os3 = new OrdemServico();
                os3.setNumeroOs("#00126");
                os3.setCliente("Ana Lima");
                os3.setServico("Cartões");
                os3.setPrazo(LocalDate.of(2026, 11, 18));
                os3.setStatus(StatusOrdem.CONCLUIDA);

                repository.save(os1);
                repository.save(os2);
                repository.save(os3);
            }
        };
    }
}