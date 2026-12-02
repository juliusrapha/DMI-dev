package gestaomateriais.modelo;

import gestaomateriais.excecoes.RegraNegocioException;
import gestaomateriais.util.Formato;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class Gestor extends Utilizador {
    private static final long serialVersionUID = 1L;

    private final List<ListaMateriais> listasRecebidas = new ArrayList<>();

    public Gestor(int id, String nome, String senha) {
        super(id, nome, Perfil.GESTOR, senha);
    }

    // ---------- caixa de entrada ----------
    void receberLista(ListaMateriais lista) {
        if (!listasRecebidas.contains(lista)) listasRecebidas.add(lista);
    }

    public List<ListaMateriais> getListasRecebidas() { return Collections.unmodifiableList(listasRecebidas); }

    public List<ListaMateriais> listasPorEstado(EstadoLista estado) {
        List<ListaMateriais> r = new ArrayList<>();
        for (ListaMateriais l : listasRecebidas) if (l.getEstado() == estado) r.add(l);
        return r;
    }

    /** Gestor analisa a lista e aprova-a (Pendente -> Aprovada). */
    public void aprovarLista(ListaMateriais lista) {
        if (!listasRecebidas.contains(lista)) throw new RegraNegocioException("Esta lista não foi enviada ao Gestor.");
        if (lista.getEstado() != EstadoLista.PENDENTE) {
            throw new RegraNegocioException("Só listas PENDENTES podem ser aprovadas (estado actual: " + lista.getEstado() + ").");
        }
        lista.setEstado(EstadoLista.APROVADA);
    }

    // ---------- Grupo II.2 ----------
    /** Compra usando os preços já definidos nos itens da lista. */
    public double comprarEDisponibilizar(ListaMateriais lista, Obra obra) {
        return comprarEDisponibilizar(lista, obra, null);
    }

    /**
     * Compra os materiais da lista APROVADA, dá-lhes entrada no stock da obra e actualiza o total gasto.
     * @param precosReais preços de compra por código (opcional; tem prioridade sobre o preço do item)
     * @return valor total da compra
     */
    public double comprarEDisponibilizar(ListaMateriais lista, Obra obra, Map<String, Double> precosReais) {
        if (lista.getEstado() != EstadoLista.APROVADA) {
            throw new RegraNegocioException("Só é possível comprar listas APROVADAS (estado actual: " + lista.getEstado() + ").");
        }
        double[] precos = new double[lista.listarItens().size()];
        double total = 0;
        int i = 0;
        for (ItemLista it : lista.listarItens()) {
            double p = it.getPrecoUnitario();
            if (precosReais != null && precosReais.containsKey(it.getCodigo())) p = precosReais.get(it.getCodigo());
            if (p <= 0) throw new RegraNegocioException("Defina o preço unitário de " + it.getDesignacao() + " antes de comprar.");
            precos[i++] = p;
            total += it.getQuantidade() * p;
        }
        if (!obra.cabeNoOrcamento(total)) {
            throw new RegraNegocioException("Compra de " + Formato.moeda(total) + " excede o orçamento disponível ("
                    + Formato.moeda(obra.getOrcamento() - obra.getTotalGasto()) + ").");
        }
        i = 0;
        for (ItemLista it : lista.listarItens()) {
            it.setPrecoUnitario(precos[i]);
            obra.receberMaterial(it.getCodigo(), it.getDesignacao(), it.getUnidade(), precos[i], it.getQuantidade());
            i++;
        }
        obra.registarGasto(total);
        lista.setEstado(EstadoLista.ADQUIRIDA);
        return total;
    }

    /** Grupo II.4: gastos, progresso, estimativa de término e custo remanescente. */
    @Override
    public String apresentarRelatorioFinal(Obra obra) {
        return relatorio(obra, LocalDate.now());
    }

    public String relatorio(Obra obra, LocalDate hoje) {
        StringBuilder sb = new StringBuilder();
        sb.append("========== RELATÓRIO FINAL — GESTOR ==========\n");
        sb.append("Gestor: ").append(getNome()).append("\n");
        sb.append("Obra: ").append(obra.getNome()).append("\n\n");
        sb.append("Orçamento:            ").append(Formato.moeda(obra.getOrcamento())).append("\n");
        sb.append("Gasto com materiais:  ").append(Formato.moeda(obra.getTotalGasto()))
          .append(" (").append(Formato.percentagem(obra.getPercentagemOrcamentoGasto())).append(" do orçamento)\n");
        sb.append("Saldo do orçamento:   ").append(Formato.moeda(obra.getOrcamento() - obra.getTotalGasto())).append("\n");
        sb.append("Custo já consumido:   ").append(Formato.moeda(obra.getCustoConsumido())).append("\n");
        sb.append("Valor em stock:       ").append(Formato.moeda(obra.getValorEmStock())).append("\n\n");
        sb.append("Progresso da obra:    ").append(Formato.barra(obra.getPercentagemExecucao())).append(" ")
          .append(Formato.percentagem(obra.getPercentagemExecucao())).append("\n");
        sb.append("Término previsto:     ").append(Formato.data(obra.getDataPrevistaTermino())).append("\n");
        sb.append("Estimativa de término: ").append(Formato.data(obra.estimativaTermino(hoje))).append("\n");
        sb.append("Custo remanescente:   ").append(Formato.moeda(obra.custoRemanescente())).append("\n\n");

        sb.append("Listas recebidas: ").append(listasRecebidas.size()).append(" (");
        sb.append(listasPorEstado(EstadoLista.PENDENTE).size()).append(" pendentes, ");
        sb.append(listasPorEstado(EstadoLista.APROVADA).size()).append(" aprovadas, ");
        sb.append(listasPorEstado(EstadoLista.ADQUIRIDA).size()).append(" adquiridas)\n");
        return sb.toString();
    }
}
