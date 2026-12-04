package sgos.service;

import java.util.List;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import sgos.model.HistoricoAlteracao;
import sgos.model.OrdemServico;
import sgos.model.StatusOrdem;
import sgos.model.TipoAlteracao;
import sgos.repository.HistoricoAlteracaoRepository;

@Service
public class HistoricoService {

    private final HistoricoAlteracaoRepository repository;

    public HistoricoService(HistoricoAlteracaoRepository repository) {
        this.repository = repository;
    }

    public List<HistoricoAlteracao> listar(Long ordemId) {
        return repository.findByOrdemIdOrderByDataHoraDescIdDesc(ordemId);
    }

    @Transactional
    public void registrar(OrdemServico ordem,
                          TipoAlteracao tipo,
                          StatusOrdem statusAnterior,
                          StatusOrdem statusNovo,
                          String descricao) {
        HistoricoAlteracao historico = new HistoricoAlteracao(
                ordem,
                tipo,
                statusAnterior,
                statusNovo,
                descricao
        );
        repository.save(historico);
    }
}