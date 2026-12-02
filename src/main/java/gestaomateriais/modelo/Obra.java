package gestaomateriais.modelo;

import gestaomateriais.excecoes.RegraNegocioException;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Obra: agrega o stock de materiais e o registo de consumos. */
public class Obra implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nome;
    private double orcamento;
    private LocalDate dataInicio;
    private LocalDate dataPrevistaTermino;
    private double percentagemExecucao;
    private double totalGasto;
    private final Map<String, Material> stock = new LinkedHashMap<>();
    private final List<Consumo> consumos = new ArrayList<>();

    public Obra(String nome, double orcamento, LocalDate dataInicio, LocalDate dataPrevistaTermino) {
        if (nome == null || nome.trim().isEmpty()) throw new RegraNegocioException("O nome da obra é obrigatório.");
        if (orcamento <= 0) throw new RegraNegocioException("O orçamento deve ser maior que zero.");
        if (dataInicio == null || dataPrevistaTermino == null) throw new RegraNegocioException("As datas são obrigatórias.");
        if (!dataPrevistaTermino.isAfter(dataInicio)) {
            throw new RegraNegocioException("A data prevista de término deve ser posterior à data de início.");
        }
        this.nome = nome.trim();
        this.orcamento = orcamento;
        this.dataInicio = dataInicio;
        this.dataPrevistaTermino = dataPrevistaTermino;
        this.percentagemExecucao = 0;
        this.totalGasto = 0;
    }

    // ---------- getters ----------
    public String getNome() { return nome; }
    public double getOrcamento() { return orcamento; }
    public LocalDate getDataInicio() { return dataInicio; }
    public LocalDate getDataPrevistaTermino() { return dataPrevistaTermino; }
    public double getPercentagemExecucao() { return percentagemExecucao; }
    public double getTotalGasto() { return totalGasto; }
    public Collection<Material> getStock() { return Collections.unmodifiableCollection(stock.values()); }
    public List<Consumo> getConsumos() { return Collections.unmodifiableList(consumos); }

    // ---------- stock ----------
    public Material getMaterial(String codigo) {
        Material m = stock.get(Material.normalizarCodigo(codigo));
        if (m == null) throw new RegraNegocioException("O material '" + codigo + "' não existe no stock da obra.");
        return m;
    }

    public boolean existeMaterial(String codigo) {
        return stock.containsKey(Material.normalizarCodigo(codigo));
    }

    /** Dá entrada de material no stock (cria o material se ainda não existir; actualiza o preço para o da última compra). */
    public void receberMaterial(String codigo, String designacao, String unidade, double precoUnitario, double quantidade) {
        if (quantidade <= 0) throw new RegraNegocioException("A quantidade deve ser maior que zero.");
        String cod = Material.normalizarCodigo(codigo);
        Material m = stock.get(cod);
        if (m == null) {
            stock.put(cod, new Material(cod, designacao, unidade, precoUnitario, quantidade));
        } else {
            m.setPrecoUnitario(precoUnitario);
            m.actualizarStock(quantidade);
        }
    }

    // ---------- gastos ----------
    public boolean cabeNoOrcamento(double valor) {
        return totalGasto + valor <= orcamento + 1e-9;
    }

    public void registarGasto(double valor) {
        if (valor < 0) throw new RegraNegocioException("O valor gasto não pode ser negativo.");
        if (!cabeNoOrcamento(valor)) {
            throw new RegraNegocioException("A compra excede o orçamento da obra (disponível: "
                    + (orcamento - totalGasto) + ").");
        }
        totalGasto += valor;
    }

    // ---------- consumo e evolução ----------
    /** Regista o consumo, validando que a quantidade não excede o stock disponível. */
    public void registarConsumo(String codigo, double quantidade, String observacao, LocalDate data) {
        if (quantidade <= 0) throw new RegraNegocioException("A quantidade a usar deve ser maior que zero.");
        Material m = getMaterial(codigo);
        if (quantidade > m.getQuantidadeStock()) {
            throw new RegraNegocioException("Quantidade (" + quantidade + ") excede o stock disponível ("
                    + m.getQuantidadeStock() + " " + m.getUnidade() + ") de " + m.getDesignacao() + ".");
        }
        consumos.add(new Consumo(m, quantidade, data, observacao));
        m.actualizarStock(-quantidade);
    }

    public void validarEvolucao(double novaPercentagem) {
        if (novaPercentagem < 0 || novaPercentagem > 100) {
            throw new RegraNegocioException("A percentagem de execução deve estar entre 0 e 100.");
        }
        if (novaPercentagem < percentagemExecucao) {
            throw new RegraNegocioException("A evolução não pode diminuir (actual: " + percentagemExecucao + "%).");
        }
    }

    public void actualizarEvolucao(double novaPercentagem) {
        validarEvolucao(novaPercentagem);
        this.percentagemExecucao = novaPercentagem;
    }

    // ---------- indicadores ----------
    public double getCustoConsumido() {
        double t = 0;
        for (Consumo c : consumos) t += c.custo();
        return t;
    }

    public double getValorEmStock() {
        double t = 0;
        for (Material m : stock.values()) t += m.valorEmStock();
        return t;
    }

    /** % do orçamento já gasto em materiais. */
    public double getPercentagemOrcamentoGasto() {
        return totalGasto * 100.0 / orcamento;
    }

    /** Estimativa de término por extrapolação linear: dias decorridos / (execução/100). */
    public LocalDate estimativaTermino(LocalDate hoje) {
        if (percentagemExecucao >= 100) return hoje;
        if (percentagemExecucao <= 0) return dataPrevistaTermino;
        long decorridos = Math.max(1, ChronoUnit.DAYS.between(dataInicio, hoje));
        long total = Math.round(decorridos * 100.0 / percentagemExecucao);
        return dataInicio.plusDays(total);
    }

    public LocalDate estimativaTermino() { return estimativaTermino(LocalDate.now()); }

    /** Custo remanescente: custo total projectado (gasto * 100 / execução) menos o já gasto. */
    public double custoRemanescente() {
        if (percentagemExecucao >= 100) return 0;
        if (percentagemExecucao <= 0) return Math.max(0, orcamento - totalGasto);
        double projectado = totalGasto * 100.0 / percentagemExecucao;
        return Math.max(0, projectado - totalGasto);
    }

    @Override
    public String toString() {
        return nome + " (" + percentagemExecucao + "%)";
    }
}
