package gestaomateriais.persistencia;

import gestaomateriais.excecoes.RegraNegocioException;
import gestaomateriais.modelo.Gestor;
import gestaomateriais.modelo.ListaMateriais;
import gestaomateriais.modelo.Obra;
import gestaomateriais.modelo.Tecnico;
import gestaomateriais.modelo.Utilizador;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Todo o estado do sistema; é isto que se grava/carrega do ficheiro. */
public class DadosSistema implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Gestor gestor;
    private final Tecnico tecnico;
    private Obra obra;
    private final List<ListaMateriais> listas = new ArrayList<>();
    private int ultimoIdLista = 0;

    public DadosSistema(Gestor gestor, Tecnico tecnico) {
        this.gestor = gestor;
        this.tecnico = tecnico;
    }

    /** Utilizadores definidos no enunciado: Gestor/exameG e Tecnico/exameT. */
    public static DadosSistema criarPadrao() {
        return new DadosSistema(new Gestor(1, "Gestor", "exameG"), new Tecnico(2, "Tecnico", "exameT"));
    }

    public Gestor getGestor() { return gestor; }
    public Tecnico getTecnico() { return tecnico; }
    public Obra getObra() { return obra; }
    public void setObra(Obra obra) { this.obra = obra; }
    public boolean temObra() { return obra != null; }

    /** Devolve a obra ou lança excepção se ainda não foi criada. */
    public Obra exigirObra() {
        if (obra == null) throw new RegraNegocioException("Ainda não existe nenhuma obra. Crie a obra primeiro.");
        return obra;
    }

    /** Cria uma nova lista em nome do Técnico e regista-a. */
    public ListaMateriais novaLista() {
        ListaMateriais l = tecnico.criarLista(++ultimoIdLista);
        listas.add(l);
        return l;
    }

    public List<ListaMateriais> getListas() { return Collections.unmodifiableList(listas); }

    /** Login: devolve o Utilizador (Gestor ou Tecnico) ou lança excepção se as credenciais forem inválidas. */
    public Utilizador autenticar(String nome, String senha) {
        if (gestor.autenticar(nome, senha)) return gestor;
        if (tecnico.autenticar(nome, senha)) return tecnico;
        throw new RegraNegocioException("Nome de utilizador ou senha inválidos.");
    }
}
