package sgos.model;

public enum Prioridade {
    BAIXA("Baixa", "low"),
    NORMAL("Normal", "normal"),
    ALTA("Alta", "high"),
    URGENTE("Urgente", "urgent");

    private final String descricao;
    private final String cssClass;

    Prioridade(String descricao, String cssClass) {
        this.descricao = descricao;
        this.cssClass = cssClass;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getCssClass() {
        return cssClass;
    }
}
