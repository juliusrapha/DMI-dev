package gestaomateriais.modelo;

import gestaomateriais.excecoes.RegraNegocioException;
import java.io.Serializable;

/** Linha de uma lista de materiais. O preço pode ficar a 0 até o Gestor o definir na compra. */
public class ItemLista implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String codigo;
    private final String designacao;
    private final String unidade;
    private double quantidade;
    private double precoUnitario;

    public ItemLista(String codigo, String designacao, String unidade, double quantidade, double precoUnitario) {
        this.codigo = Material.normalizarCodigo(codigo);
        if (designacao == null || designacao.trim().isEmpty()) throw new RegraNegocioException("A designação é obrigatória.");
        if (unidade == null || unidade.trim().isEmpty()) throw new RegraNegocioException("A unidade é obrigatória.");
        this.designacao = designacao.trim();
        this.unidade = unidade.trim();
        setQuantidade(quantidade);
        setPrecoUnitario(precoUnitario);
    }

    public ItemLista(String codigo, String designacao, String unidade, double quantidade) {
        this(codigo, designacao, unidade, quantidade, 0);
    }

    public String getCodigo() { return codigo; }
    public String getDesignacao() { return designacao; }
    public String getUnidade() { return unidade; }

    public double getQuantidade() { return quantidade; }
    public void setQuantidade(double quantidade) {
        if (quantidade <= 0) throw new RegraNegocioException("A quantidade deve ser maior que zero.");
        this.quantidade = quantidade;
    }

    public double getPrecoUnitario() { return precoUnitario; }
    public void setPrecoUnitario(double precoUnitario) {
        if (precoUnitario < 0) throw new RegraNegocioException("O preço não pode ser negativo.");
        this.precoUnitario = precoUnitario;
    }

    public double subtotal() { return quantidade * precoUnitario; }

    @Override
    public String toString() {
        return codigo + " - " + designacao + ": " + quantidade + " " + unidade;
    }
}
