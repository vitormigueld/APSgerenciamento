package sgos.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * Registro de auditoria de uma alteração em uma O.S.
 * Só pode ser criado e consultado: não há setters nem rota para editar ou apagar.
 */
@Entity
public class HistoricoAlteracao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "ordem_id", nullable = false)
    private OrdemServico ordem;

    

    @Column(nullable = false)
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoAlteracao tipo;

    @Enumerated(EnumType.STRING)
    private StatusOrdem statusAnterior;

    @Enumerated(EnumType.STRING)
    private StatusOrdem statusNovo;

    @Column(length = 500)
    private String descricao;

    protected HistoricoAlteracao() {
        // exigido pelo JPA
    }

    public HistoricoAlteracao(OrdemServico ordem, TipoAlteracao tipo,
                              StatusOrdem statusAnterior, StatusOrdem statusNovo, String descricao) {
        this.ordem = ordem;
        this.tipo = tipo;
        this.statusAnterior = statusAnterior;
        this.statusNovo = statusNovo;
        this.descricao = descricao;
        this.dataHora = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public OrdemServico getOrdem() {
        return ordem;
    }

   

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public TipoAlteracao getTipo() {
        return tipo;
    }

    public StatusOrdem getStatusAnterior() {
        return statusAnterior;
    }

    public StatusOrdem getStatusNovo() {
        return statusNovo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setOrdemServico(OrdemServico osSalva) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setOrdemServico'");
    }

    public void setUsuario(Usuario usuarioLogado) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setUsuario'");
    }

    public void setDataAlteracao(LocalDateTime conclusao) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setDataAlteracao'");
    }

    public void setTipoAlteracao(TipoAlteracao conclusao) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setTipoAlteracao'");
    }

    public void setDescricao(String string) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setDescricao'");
    }
}
