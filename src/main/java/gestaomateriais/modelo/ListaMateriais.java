package gestaomateriais.modelo;

import gestaomateriais.excecoes.RegraNegocioException;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Lista de materiais elaborada pelo Técnico (estado: Pendente, Aprovada, Adquirida). */
public class ListaMateriais implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final String criadaPor;
    private final LocalDate dataCriacao;
    private EstadoLista estado = EstadoLista.PENDENTE;
    private boolean enviada = false;
    private final List<ItemLista> itens = new ArrayList<>();

    public ListaMateriais(int id, String criadaPor) {
        this.id = id;
        this.criadaPor = criadaPor;
        this.dataCriacao = LocalDate.now();
    }

    public int getId() { return id; }
    public String getCriadaPor() { return criadaPor; }
    public LocalDate getDataCriacao() { return dataCriacao; }
    public EstadoLista getEstado() { return estado; }
    public boolean isEnviada() { return enviada; }

    // visíveis apenas dentro do pacote (usados por Tecnico e Gestor)
    void setEstado(EstadoLista estado) { this.estado = estado; }
    void marcarEnviada() { this.enviada = true; }

    private void verificarEditavel() {
        if (estado != EstadoLista.PENDENTE || enviada) {
            throw new RegraNegocioException("A lista #" + id + " já foi enviada e não pode ser alterada.");
        }
    }

    /** Adiciona um item; se o código já existir, soma as quantidades. */
    public void adicionarItem(ItemLista novo) {
        verificarEditavel();
        for (ItemLista it : itens) {
            if (it.getCodigo().equals(novo.getCodigo())) {
                it.setQuantidade(it.getQuantidade() + novo.getQuantidade());
                return;
            }
        }
        itens.add(novo);
    }

    public void removerItem(String codigo) {
        verificarEditavel();
        String cod = Material.normalizarCodigo(codigo);
        if (!itens.removeIf(it -> it.getCodigo().equals(cod))) {
            throw new RegraNegocioException("O item '" + cod + "' não existe na lista.");
        }
    }

    public List<ItemLista> listarItens() { return Collections.unmodifiableList(itens); }
    public boolean isVazia() { return itens.isEmpty(); }

    public double totalEstimado() {
        double t = 0;
        for (ItemLista it : itens) t += it.subtotal();
        return t;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Lista #" + id + " [" + estado + "] por " + criadaPor + "\n");
        for (ItemLista it : itens) sb.append("   - ").append(it).append("\n");
        return sb.toString();
    }
}
