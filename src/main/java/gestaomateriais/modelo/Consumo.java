package gestaomateriais.modelo;

import java.io.Serializable;
import java.time.LocalDate;

/** Registo de consumo de um material na obra. */
public class Consumo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String codigoMaterial;
    private final String designacao;
    private final String unidade;
    private final double quantidade;
    private final double precoUnitario; // preço no momento do consumo
    private final LocalDate data;
    private final String observacao;

    public Consumo(Material m, double quantidade, LocalDate data, String observacao) {
        this.codigoMaterial = m.getCodigo();
        this.designacao = m.getDesignacao();
        this.unidade = m.getUnidade();
        this.quantidade = quantidade;
        this.precoUnitario = m.getPrecoUnitario();
        this.data = data;
        this.observacao = observacao == null ? "" : observacao;
    }

    public String getCodigoMaterial() { return codigoMaterial; }
    public String getDesignacao() { return designacao; }
    public String getUnidade() { return unidade; }
    public double getQuantidade() { return quantidade; }
    public double getPrecoUnitario() { return precoUnitario; }
    public LocalDate getData() { return data; }
    public String getObservacao() { return observacao; }
    public double custo() { return quantidade * precoUnitario; }

    @Override
    public String toString() {
        return data + " | " + codigoMaterial + " | " + quantidade + " " + unidade + " | " + observacao;
    }
}
