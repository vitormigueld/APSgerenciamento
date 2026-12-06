package sgos.repository;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sgos.model.Pagamento;

public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {

    @Query("SELECT COALESCE(SUM(p.valor), 0) FROM Pagamento p WHERE p.ordemServico.status <> sgos.model.StatusOrdem.CANCELADA")
    BigDecimal somarTotalRecebido();

    @Query("SELECT COALESCE(SUM(p.valor), 0) FROM Pagamento p WHERE p.ordemServico.id = :ordemId")
    BigDecimal somarPagoPorOrdem(@Param("ordemId") Long ordemId);

    List<Pagamento> findByOrdemServicoIdOrderByDataPagamentoDesc(Long ordemId);
}