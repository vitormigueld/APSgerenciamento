package sgos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import sgos.model.HistoricoAlteracao;

public interface HistoricoAlteracaoRepository extends JpaRepository<HistoricoAlteracao, Long> {

    // Do registro mais recente para o mais antigo
    List<HistoricoAlteracao> findByOrdemIdOrderByDataHoraDescIdDesc(Long ordemId);
}
