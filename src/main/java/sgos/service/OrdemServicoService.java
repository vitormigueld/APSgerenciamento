package sgos.service;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sgos.model.OrdemServico;
import sgos.model.StatusOrdem;
import sgos.repository.OrdemServicoRepository;

@Service
public class OrdemServicoService {

    private final OrdemServicoRepository ordemServicoRepository;

    public OrdemServicoService(OrdemServicoRepository ordemServicoRepository) {
        this.ordemServicoRepository = ordemServicoRepository;
    }

    @Transactional
    public OrdemServico criar(OrdemServico os) {
        if (os.getStatus() == null) {
            os.setStatus(StatusOrdem.ABERTA);
        }
        if (os.getDataAbertura() == null) {
            os.setDataAbertura(LocalDate.now());
        }
        if (os.getValorPago() == null) {
            os.setValorPago(BigDecimal.ZERO);
        }
        if (os.getDescricao() != null && os.getDescricao().isBlank()) {
            os.setDescricao(null);
        }

        OrdemServico salva = ordemServicoRepository.save(os);
        if (salva.getId() != null && (salva.getNumeroOs() == null || salva.getNumeroOs().isBlank())) {
            salva.setNumeroOs(String.format("#%05d", salva.getId()));
            salva = ordemServicoRepository.save(salva);
        }
        return salva;
    }

    @Transactional
public OrdemServico atualizar(Long id, OrdemServico dados) {
    OrdemServico existente = buscarPorId(id);
    if (existente.getStatus() == StatusOrdem.CANCELADA) {
        throw new IllegalStateException("Não é possível atualizar uma ordem de serviço cancelada.");
    }

    if (dados.getCliente() != null) {
        existente.setCliente(dados.getCliente());
    }
    if (dados.getServico() != null) {
        existente.setServico(dados.getServico().trim());
    }
    if (dados.getQuantidade() != null) {
        existente.setQuantidade(dados.getQuantidade());
    }
    if (dados.getValorTotal() != null) {
        existente.setValorTotal(dados.getValorTotal());
    }
    if (dados.getValorPago() != null) {
        existente.setValorPago(dados.getValorPago());
    }
    if (dados.getPrazo() != null) {
        existente.setPrazo(dados.getPrazo());
    }
    if (dados.getDescricao() != null) {
        existente.setDescricao(dados.getDescricao().isBlank() ? null : dados.getDescricao().trim());
    }

    return ordemServicoRepository.save(existente);
}
    @Transactional
    public OrdemServico cancelar(Long id) {
        OrdemServico existente = buscarPorId(id);
        if (existente.getStatus() == StatusOrdem.CANCELADA) {
            throw new IllegalStateException("Ordem de serviço já está cancelada.");
        }
        existente.setStatus(StatusOrdem.CANCELADA);
        return ordemServicoRepository.save(existente);
    }

    @Transactional
    public void alterarStatus(Long id, StatusOrdem status, Object observacao) {
        OrdemServico existente = buscarPorId(id);
        existente.setStatus(status);
        ordemServicoRepository.save(existente);
    }

    public static boolean pagamentoValido(BigDecimal valorTotal, BigDecimal valorPago) {
        if (valorTotal == null || valorPago == null) {
            return false;
        }
        return valorPago.compareTo(BigDecimal.ZERO) >= 0 && valorPago.compareTo(valorTotal) <= 0;
    }

    private OrdemServico buscarPorId(Long id) {
        return ordemServicoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ordem de serviço não encontrada: " + id));
    }
}