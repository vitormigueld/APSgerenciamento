package sgos.model;


import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "itens_ordem_servico")
public class ItemOrdemServico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ordem_servico_id", nullable = false)
    private OrdemServico ordemServico;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "servico_id", nullable = false)
    private Servico servico;

    @Column(nullable = false)
    private Integer quantidade = 1;

    @Column(name = "valor_unitario_cobrado", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorUnitarioCobrado = BigDecimal.ZERO;

    public ItemOrdemServico() {}

    public ItemOrdemServico(Servico servico, Integer quantidade) {
        this.servico = servico;
        this.quantidade = quantidade;
        this.valorUnitarioCobrado = servico.getValorUnitario();
    }

    @Transient
    public BigDecimal getSubtotal() {
        if (valorUnitarioCobrado == null || quantidade == null) {
            return BigDecimal.ZERO;
        }
        return valorUnitarioCobrado.multiply(BigDecimal.valueOf(quantidade));
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public OrdemServico getOrdemServico() { return ordemServico; }
    public void setOrdemServico(OrdemServico ordemServico) { this.ordemServico = ordemServico; }

    public Servico getServico() { return servico; }
    public void setServico(Servico servico) { this.servico = servico; }

    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }

    public BigDecimal getValorUnitarioCobrado() { return valorUnitarioCobrado; }
    public void setValorUnitarioCobrado(BigDecimal valorUnitarioCobrado) { this.valorUnitarioCobrado = valorUnitarioCobrado; }
}