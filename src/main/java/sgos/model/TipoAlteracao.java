package sgos.model;

public enum TipoAlteracao {
    CRIACAO("Abertura"),
    STATUS("Mudança de status"),
    EDICAO("Edição"),
    PAGAMENTO("Pagamento"),
    CANCELAMENTO("Cancelamento");

    private final String descricao;

    TipoAlteracao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
