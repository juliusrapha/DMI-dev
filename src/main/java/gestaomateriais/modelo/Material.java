package gestaomateriais.modelo;

import gestaomateriais.excecoes.RegraNegocioException;
import java.io.Serializable;

/** Material de construção (código, designação, unidade, preço unitário, quantidade em stock). */
public class Material implements Serializable {
    private static final long serialVersionUID = 1L;

    private String codigo;
    private String designacao;
    private String unidade;
    private double precoUnitario;
    private double quantidadeStock;

    public Material(String codigo, String designacao, String unidade, double precoUnitario, double quantidadeStock) {
        setCodigo(codigo);
        setDesignacao(designacao);
        setUnidade(unidade);
        setPrecoUnitario(precoUnitario);
        setQuantidadeStock(quantidadeStock);
    }

    /** Construtor com stock inicial = 0. */
    public Material(String codigo, String designacao, String unidade, double precoUnitario) {
        this(codigo, designacao, unidade, precoUnitario, 0);
    }

    /** Normaliza códigos (sem espaços, maiúsculas) para que "cim01" e "CIM01" sejam o mesmo material. */
    public static String normalizarCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new RegraNegocioException("O código do material é obrigatório.");
        }
        return codigo.trim().toUpperCase();
    }

    private static String texto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new RegraNegocioException("O campo '" + campo + "' é obrigatório.");
        }
        return valor.trim();
    }

    // ---------- getters / setters validados ----------
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = normalizarCodigo(codigo); }

    public String getDesignacao() { return designacao; }
    public void setDesignacao(String designacao) { this.designacao = texto(designacao, "designação"); }

    public String getUnidade() { return unidade; }
    public void setUnidade(String unidade) { this.unidade = texto(unidade, "unidade"); }

    public double getPrecoUnitario() { return precoUnitario; }
    public void setPrecoUnitario(double precoUnitario) {
        if (precoUnitario < 0) throw new RegraNegocioException("O preço unitário não pode ser negativo.");
        this.precoUnitario = precoUnitario;
    }

    public double getQuantidadeStock() { return quantidadeStock; }
    public void setQuantidadeStock(double quantidadeStock) {
        if (quantidadeStock < 0) throw new RegraNegocioException("O stock não pode ser negativo.");
        this.quantidadeStock = quantidadeStock;
    }

    // ---------- actualização de stock ----------
    /** Actualiza o stock: variação positiva = entrada, negativa = saída. Nunca deixa o stock ficar negativo. */
    public void actualizarStock(double variacao) {
        if (quantidadeStock + variacao < 0) {
            throw new RegraNegocioException("Stock insuficiente de " + designacao + ": disponível "
                    + quantidadeStock + " " + unidade + ", pedido " + (-variacao) + ".");
        }
        quantidadeStock += variacao;
    }

    public double valorEmStock() { return precoUnitario * quantidadeStock; }

    @Override
    public String toString() {
        return codigo + " - " + designacao + " (" + quantidadeStock + " " + unidade + " @ " + precoUnitario + ")";
    }
}
