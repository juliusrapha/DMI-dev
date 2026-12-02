package gestaomateriais.modelo;

/** Estados de uma lista de materiais: Pendente -> Aprovada -> Adquirida. */
public enum EstadoLista {
    PENDENTE("Pendente"), APROVADA("Aprovada"), ADQUIRIDA("Adquirida");

    private final String descricao;
    EstadoLista(String descricao) { this.descricao = descricao; }
    @Override public String toString() { return descricao; }
}
