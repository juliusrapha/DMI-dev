package gestaomateriais.modelo;

import gestaomateriais.excecoes.RegraNegocioException;
import gestaomateriais.util.Formato;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class Tecnico extends Utilizador {
    private static final long serialVersionUID = 1L;

    public Tecnico(int id, String nome, String senha) {
        super(id, nome, Perfil.TECNICO, senha);
    }

    /** Grupo II.1 (parte a): cria uma lista vazia em nome do Técnico. */
    public ListaMateriais criarLista(int idLista) {
        return new ListaMateriais(idLista, getNome());
    }

    /** Grupo II.1 (parte b): envia a lista ao Gestor. */
    public void enviarLista(ListaMateriais lista, Gestor gestor) {
        if (lista == null || gestor == null) throw new RegraNegocioException("Lista e Gestor são obrigatórios.");
        if (lista.isVazia()) throw new RegraNegocioException("Não é possível enviar uma lista vazia.");
        if (lista.isEnviada()) throw new RegraNegocioException("A lista #" + lista.getId() + " já foi enviada.");
        lista.marcarEnviada();
        gestor.receberLista(lista);
    }

    /** Grupo II.3: regista o uso de material (valida stock) e actualiza a evolução da obra. */
    public void registarUso(Obra obra, String codigo, double quantidade, double novaPercentagem, String observacao) {
        registarUso(obra, codigo, quantidade, novaPercentagem, observacao, LocalDate.now());
    }

    public void registarUso(Obra obra, String codigo, double quantidade, double novaPercentagem,
                            String observacao, LocalDate data) {
        obra.validarEvolucao(novaPercentagem);                   // valida antes de mexer no stock (operação atómica)
        obra.registarConsumo(codigo, quantidade, observacao, data);
        obra.actualizarEvolucao(novaPercentagem);
    }

    /** Grupo II.4: ponto de situação da evolução da obra. */
    @Override
    public String apresentarRelatorioFinal(Obra obra) {
        StringBuilder sb = new StringBuilder();
        sb.append("========== RELATÓRIO FINAL — TÉCNICO ==========\n");
        sb.append("Técnico: ").append(getNome()).append("\n");
        sb.append("Obra: ").append(obra.getNome()).append("\n");
        sb.append("Período: ").append(Formato.data(obra.getDataInicio())).append(" a ")
          .append(Formato.data(obra.getDataPrevistaTermino())).append("\n");
        sb.append("Evolução: ").append(Formato.barra(obra.getPercentagemExecucao())).append(" ")
          .append(Formato.percentagem(obra.getPercentagemExecucao())).append("\n\n");

        sb.append("Materiais utilizados:\n");
        Map<String, double[]> agregado = new LinkedHashMap<>();   // código -> {quantidade, custo}
        Map<String, String> nomes = new LinkedHashMap<>();
        for (Consumo c : obra.getConsumos()) {
            double[] v = agregado.computeIfAbsent(c.getCodigoMaterial(), k -> new double[2]);
            v[0] += c.getQuantidade();
            v[1] += c.custo();
            nomes.put(c.getCodigoMaterial(), c.getDesignacao() + " (" + c.getUnidade() + ")");
        }
        if (agregado.isEmpty()) sb.append("  (nenhum consumo registado)\n");
        for (Map.Entry<String, double[]> e : agregado.entrySet()) {
            sb.append(String.format("  - %s %s: %s\n", e.getKey(), nomes.get(e.getKey()),
                    Formato.numero(e.getValue()[0])));
        }

        sb.append("\nStock ainda disponível na obra:\n");
        if (obra.getStock().isEmpty()) sb.append("  (vazio)\n");
        for (Material m : obra.getStock()) {
            sb.append(String.format("  - %s %s: %s %s\n", m.getCodigo(), m.getDesignacao(),
                    Formato.numero(m.getQuantidadeStock()), m.getUnidade()));
        }
        return sb.toString();
    }
}
