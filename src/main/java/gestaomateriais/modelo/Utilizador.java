package gestaomateriais.modelo;

import gestaomateriais.excecoes.RegraNegocioException;
import java.io.Serializable;

/** Utilizador do sistema (id, nome, perfil). O nome é também o nome de utilizador do login. */
public abstract class Utilizador implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final String nome;
    private final Perfil perfil;
    private final String senha;

    protected Utilizador(int id, String nome, Perfil perfil, String senha) {
        if (nome == null || nome.trim().isEmpty()) throw new RegraNegocioException("O nome é obrigatório.");
        if (senha == null || senha.isEmpty()) throw new RegraNegocioException("A senha é obrigatória.");
        this.id = id;
        this.nome = nome.trim();
        this.perfil = perfil;
        this.senha = senha;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public Perfil getPerfil() { return perfil; }

    public boolean autenticar(String nomeUtilizador, String senhaIntroduzida) {
        return nome.equals(nomeUtilizador == null ? null : nomeUtilizador.trim())
                && senha.equals(senhaIntroduzida);
    }

    /** Método polimórfico: cada perfil devolve o seu relatório final da obra. */
    public abstract String apresentarRelatorioFinal(Obra obra);

    @Override
    public String toString() { return nome + " (" + perfil + ")"; }
}
