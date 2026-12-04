
package sgos.model;

public enum StatusOrdem {
    PENDENTE("Pendente", "pending"),
    EM_PRODUCAO("Em produção", "production"),
    CONCLUIDA("Concluída", "completed"), ABERTA, CANCELADA;

    private final String descricao;
    private final String cssClass;

    StatusOrdem(String descricao, String cssClass) {
        this.descricao = descricao;
        this.cssClass = cssClass;
    }

     StatusOrdem() {
        this.descricao = "";
        this.cssClass = "";
       
    }

    public String getDescricao() {
        return descricao;
    }

    public String getCssClass() {
        return cssClass;
    }
}