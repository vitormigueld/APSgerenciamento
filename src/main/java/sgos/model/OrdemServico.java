package sgos.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Transient;

@Entity
public class OrdemServico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    private String numeroOs;
    private String servico;

    @Column(length = 1000)
    private String descricao;

    private Integer quantidade = 1;
    private BigDecimal valorTotal = BigDecimal.ZERO;
    private BigDecimal valorPago = BigDecimal.ZERO;
    private LocalDate prazo;
    private LocalDate dataAbertura = LocalDate.now();
    private LocalDateTime dataConclusao;

    @Column(length = 1000)
    private String observacaoFinal;

    @Enumerated(EnumType.STRING)
    private StatusOrdem status = StatusOrdem.PENDENTE;

    @Enumerated(EnumType.STRING)
    private Prioridade prioridade = Prioridade.NORMAL;

    @OneToMany(mappedBy = "ordemServico", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemOrdemServico> itens = new ArrayList<>();

    @OneToMany(mappedBy = "ordemServico", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Pagamento> pagamentos = new ArrayList<>();

    public OrdemServico() {
    }

    @PrePersist
    public void preencherPadroesAntesDeSalvar() {
        if (this.quantidade == null) {
            this.quantidade = 1;
        }
        if (this.valorTotal == null) {
            this.valorTotal = BigDecimal.ZERO;
        }
        if (this.valorPago == null) {
            this.valorPago = BigDecimal.ZERO;
        }
        if (this.dataAbertura == null) {
            this.dataAbertura = LocalDate.now();
        }
        if (this.status == null) {
            this.status = StatusOrdem.PENDENTE;
        }
        if (this.prioridade == null) {
            this.prioridade = Prioridade.NORMAL;
        }
    }

    public void adicionarItem(ItemOrdemServico item) {
        if (item == null) {
            return;
        }
        item.setOrdemServico(this);
        if (!this.itens.contains(item)) {
            this.itens.add(item);
        }
        recalcularTotais();
    }

    public void adicionarPagamento(Pagamento pagamento) {
        if (pagamento == null) {
            return;
        }
        pagamento.setOrdemServico(this);
        if (!this.pagamentos.contains(pagamento)) {
            this.pagamentos.add(pagamento);
        }
        recalcularPago();
    }

    private void recalcularTotais() {
        this.quantidade = this.itens.stream()
                .mapToInt(i -> i.getQuantidade() != null ? i.getQuantidade() : 0)
                .sum();

        this.valorTotal = this.itens.stream()
                .map(ItemOrdemServico::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void recalcularPago() {
    if (this.pagamentos == null || this.pagamentos.isEmpty()) {
        if (this.valorPago == null) {
            this.valorPago = BigDecimal.ZERO;
        }
        return;
    }
    this.valorPago = this.pagamentos.stream()
            .map(p -> p != null && p.getValor() != null ? p.getValor() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
}

    @Transient
    public BigDecimal getSaldoRestante() {
        BigDecimal total = valorTotal != null ? valorTotal : BigDecimal.ZERO;
        BigDecimal pago = valorPago != null ? valorPago : BigDecimal.ZERO;
        return total.subtract(pago);
    }

    public void finalizar() {
        finalizar(this.observacaoFinal);
    }

    public void finalizar(String observacaoFinal) {
    if (this.status == StatusOrdem.CONCLUIDA) {
        throw new IllegalStateException("Esta O.S. já está concluída.");
    }
    if (this.status == StatusOrdem.CANCELADA) {
        throw new IllegalStateException("Não é possível finalizar uma O.S. cancelada.");
    }

    recalcularTotais();
    recalcularPago();

    BigDecimal restante = getSaldoRestante();
    if (restante.compareTo(BigDecimal.ZERO) > 0) {
        throw new IllegalStateException("Falta pagar R$ " + restante.setScale(2, java.math.RoundingMode.HALF_UP) + " para finalizar.");
    }

    if (observacaoFinal != null && !observacaoFinal.isBlank()) {
        this.observacaoFinal = observacaoFinal.trim();
    }
    this.status = StatusOrdem.CONCLUIDA;
    this.dataConclusao = LocalDateTime.now();
}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public String getNumeroOs() {
        return numeroOs;
    }

    public void setNumeroOs(String numeroOs) {
        this.numeroOs = numeroOs;
    }

    public String getServico() {
        return servico;
    }

    public void setServico(String servico) {
        this.servico = servico;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public BigDecimal getValorPago() {
        return valorPago;
    }

    public void setValorPago(BigDecimal valorPago) {
        this.valorPago = valorPago;
    }

    public LocalDate getPrazo() {
        return prazo;
    }

    public void setPrazo(LocalDate prazo) {
        this.prazo = prazo;
    }

    public LocalDate getDataAbertura() {
        return dataAbertura;
    }

    public void setDataAbertura(LocalDate dataAbertura) {
        this.dataAbertura = dataAbertura;
    }

    public LocalDateTime getDataConclusao() {
        return dataConclusao;
    }

    public void setDataConclusao(LocalDateTime dataConclusao) {
        this.dataConclusao = dataConclusao;
    }

    public String getObservacaoFinal() {
        return observacaoFinal;
    }

    public void setObservacaoFinal(String observacaoFinal) {
        this.observacaoFinal = observacaoFinal;
    }

    public StatusOrdem getStatus() {
        return status;
    }

    public void setStatus(StatusOrdem status) {
        this.status = status;
    }

    public Prioridade getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(Prioridade prioridade) {
        this.prioridade = prioridade;
    }

    public List<ItemOrdemServico> getItens() {
        return itens;
    }

    public void setItens(List<ItemOrdemServico> itens) {
        this.itens = itens;
    }

    public List<Pagamento> getPagamentos() {
        return pagamentos;
    }

    public void setPagamentos(List<Pagamento> pagamentos) {
        this.pagamentos = pagamentos;
    }
}