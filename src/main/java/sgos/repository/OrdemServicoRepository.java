
package sgos.repository;



import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import sgos.model.OrdemServico;
import sgos.model.StatusOrdem;

public interface OrdemServicoRepository extends JpaRepository<OrdemServico, Long> {
    long countByStatus(StatusOrdem status);
    List<OrdemServico> findTop10ByOrderByIdDesc();
}