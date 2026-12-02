package gestaomateriais.app;

import gestaomateriais.excecoes.RegraNegocioException;
import gestaomateriais.modelo.Gestor;
import gestaomateriais.modelo.ItemLista;
import gestaomateriais.modelo.ListaMateriais;
import gestaomateriais.modelo.Obra;
import gestaomateriais.modelo.Tecnico;
import gestaomateriais.modelo.Utilizador;
import gestaomateriais.persistencia.DadosSistema;
import gestaomateriais.persistencia.RepositorioFicheiro;
import gestaomateriais.util.Formato;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/** Grupo IV: simulação do fluxo completo (consola). A GUI em Swing deve chamar os mesmos métodos. */
public class Main {

    public static void main(String[] args) throws Exception {
        RepositorioFicheiro repo = new RepositorioFicheiro("dados/sistema.dat");
        DadosSistema dados = DadosSistema.criarPadrao();

        // ---- Login ----
        Gestor gestor = (Gestor) dados.autenticar("Gestor", "exameG");
        Tecnico tecnico = (Tecnico) dados.autenticar("Tecnico", "exameT");
        System.out.println("Login OK: " + gestor + " e " + tecnico);
        try {
            dados.autenticar("Gestor", "errada");
        } catch (RegraNegocioException e) {
            System.out.println("Login inválido (esperado): " + e.getMessage());
        }

        // ---- 1. Criação da obra ----
        LocalDate hoje = LocalDate.now();
        Obra obra = new Obra("Construção da Moradia T3 - Matola", 500_000.00, hoje.minusDays(30), hoje.plusDays(60));
        dados.setObra(obra);
        System.out.println("\n1) Obra criada: " + obra.getNome() + " | Orçamento: " + Formato.moeda(obra.getOrcamento()));

        // ---- 2. Técnico cria e envia a lista ----
        ListaMateriais lista = dados.novaLista();
        lista.adicionarItem(new ItemLista("CIM01", "Cimento 50kg", "saco", 100));
        lista.adicionarItem(new ItemLista("TIJ01", "Tijolo", "un", 2000));
        lista.adicionarItem(new ItemLista("AR01", "Areia", "m3", 15));
        lista.adicionarItem(new ItemLista("FER01", "Ferro 12mm", "barra", 80));
        tecnico.enviarLista(lista, gestor);
        System.out.println("\n2) Lista enviada pelo Técnico:\n" + lista);

        // ---- 3. Gestor aprova, compra e disponibiliza ----
        gestor.aprovarLista(lista);
        Map<String, Double> precos = new HashMap<>();
        precos.put("CIM01", 650.0);
        precos.put("TIJ01", 9.5);
        precos.put("AR01", 1800.0);
        precos.put("FER01", 480.0);
        double total = gestor.comprarEDisponibilizar(lista, obra, precos);
        System.out.println("3) Compra efectuada: " + Formato.moeda(total) + " | Estado da lista: " + lista.getEstado());

        // ---- 4. Técnico regista o uso ----
        tecnico.registarUso(obra, "CIM01", 40, 25, "Fundações", hoje.minusDays(15));
        tecnico.registarUso(obra, "TIJ01", 800, 45, "Paredes - piso 1", hoje.minusDays(5));
        tecnico.registarUso(obra, "FER01", 30, 50, "Vigas", hoje);
        System.out.println("\n4) Consumos registados: " + obra.getConsumos().size());

        // Validação: consumo acima do stock
        try {
            tecnico.registarUso(obra, "CIM01", 9999, 60, "Teste");
        } catch (RegraNegocioException e) {
            System.out.println("   Erro esperado: " + e.getMessage());
        }

        // ---- 5. Relatórios finais (polimorfismo) ----
        System.out.println();
        Utilizador[] utilizadores = { tecnico, gestor };
        for (Utilizador u : utilizadores) {
            String relatorio = u.apresentarRelatorioFinal(obra);
            System.out.println(relatorio);
            RepositorioFicheiro.exportarRelatorio("dados/relatorio_" + u.getNome().toLowerCase() + ".txt", relatorio);
        }

        // ---- 6. Persistência ----
        repo.guardar(dados);
        DadosSistema recarregado = repo.carregar();
        System.out.println("6) Dados gravados e recarregados. Obra: " + recarregado.getObra()
                + " | Gasto: " + Formato.moeda(recarregado.getObra().getTotalGasto()));
    }
}
