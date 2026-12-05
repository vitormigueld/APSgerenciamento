package sgos.repository;



import org.springframework.data.jpa.repository.JpaRepository;
import sgos.model.Servico;

public interface ServicoRepository extends JpaRepository<Servico, Long> {
}