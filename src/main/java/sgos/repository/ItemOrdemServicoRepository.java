package sgos.repository;



import org.springframework.data.jpa.repository.JpaRepository;
import sgos.model.ItemOrdemServico;

public interface ItemOrdemServicoRepository extends JpaRepository<ItemOrdemServico, Long> {
}