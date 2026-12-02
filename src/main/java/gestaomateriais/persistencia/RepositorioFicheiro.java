package gestaomateriais.persistencia;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Persistência em ficheiros: estado em ficheiro binário (serialização) e relatórios em .txt. */
public class RepositorioFicheiro {
    private final Path ficheiro;

    public RepositorioFicheiro(String caminho) {
        this.ficheiro = Paths.get(caminho);
    }

    public void guardar(DadosSistema dados) throws IOException {
        if (ficheiro.getParent() != null) Files.createDirectories(ficheiro.getParent());
        try (OutputStream os = Files.newOutputStream(ficheiro);
             ObjectOutputStream out = new ObjectOutputStream(os)) {
            out.writeObject(dados);
        }
    }

    /** Carrega o estado; se o ficheiro ainda não existir devolve um sistema novo com os utilizadores padrão. */
    public DadosSistema carregar() throws IOException {
        if (!Files.exists(ficheiro)) return DadosSistema.criarPadrao();
        try (InputStream is = Files.newInputStream(ficheiro);
             ObjectInputStream in = new ObjectInputStream(is)) {
            return (DadosSistema) in.readObject();
        } catch (ClassNotFoundException e) {
            throw new IOException("Ficheiro de dados inválido ou de versão incompatível.", e);
        }
    }

    /** Grava um relatório de texto (ex.: "dados/relatorio_gestor.txt"). */
    public static void exportarRelatorio(String caminho, String texto) throws IOException {
        Path p = Paths.get(caminho);
        if (p.getParent() != null) Files.createDirectories(p.getParent());
        Files.writeString(p, texto, StandardCharsets.UTF_8);
    }
}
