# Sistema de Gestão de Materiais de Construção (POO — Pré-Exame)

Projecto Maven (Java 21). Abrir no NetBeans: File > Open Project. A interface Swing (drag and drop) fica por fazer no pacote `gestaomateriais.gui`.
Para correr a simulação: `Main` (consola). Credenciais: Gestor/exameG e Tecnico/exameT.

## Estrutura
- `modelo`: Utilizador (abstracta), Gestor, Tecnico, Material, ItemLista, ListaMateriais, EstadoLista, Consumo, Obra, Perfil
- `persistencia`: DadosSistema (todo o estado), RepositorioFicheiro (guarda/carrega `dados/sistema.dat`; exporta relatórios .txt)
- `excecoes`: RegraNegocioException (mostrar `getMessage()` num JOptionPane)
- `util`: Formato (moeda, datas, barra)
- `app`: Main (Grupo IV)

## Como a GUI deve ligar à lógica
| Ecrã / botão | Chamada |
|---|---|
| Carregar ao abrir | `dados = repo.carregar()` |
| Login | `Utilizador u = dados.autenticar(nome, senha)`; `u instanceof Gestor` ou `Tecnico` |
| Criar obra | `dados.setObra(new Obra(nome, orcamento, inicio, fim))` |
| Nova lista | `ListaMateriais l = dados.novaLista()` |
| Adicionar / remover item | `l.adicionarItem(new ItemLista(cod, desig, un, qtd))`, `l.removerItem(cod)`, `l.listarItens()` |
| Enviar ao Gestor | `dados.getTecnico().enviarLista(l, dados.getGestor())` |
| Ver listas (Gestor) | `gestor.getListasRecebidas()`, `gestor.listasPorEstado(EstadoLista.PENDENTE)` |
| Aprovar | `gestor.aprovarLista(l)` |
| Comprar e disponibilizar | `gestor.comprarEDisponibilizar(l, obra, mapaPrecos)` |
| Registar uso | `tecnico.registarUso(obra, cod, qtd, novaPercentagem, observacao)` |
| Relatório | `u.apresentarRelatorioFinal(obra)` (polimórfico) |
| Tabela de stock / consumos | `obra.getStock()`, `obra.getConsumos()` |
| Guardar | `repo.guardar(dados)` (depois de cada operação) |

Envolver chamadas em `try { ... } catch (RegraNegocioException e) { JOptionPane.showMessageDialog(this, e.getMessage()); }`.

## Regras implementadas
- Lista só é editável enquanto Pendente e não enviada; compra só se Aprovada; compra não pode exceder o orçamento; preço tem de estar definido.
- Uso de material valida o stock; a evolução (%) tem de estar entre 0 e 100 e não pode diminuir.
- Estimativa de término = início + (dias decorridos / execução%). Custo remanescente = (gasto / execução%) − gasto (se execução = 0: orçamento − gasto).
