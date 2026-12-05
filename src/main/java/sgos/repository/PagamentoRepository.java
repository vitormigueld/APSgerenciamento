package sgos.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import sgos.model.Pagamento;

public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {
}