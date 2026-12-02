package gestaomateriais.excecoes;

/** Lançada sempre que uma regra de negócio ou validação é violada. A GUI deve mostrar getMessage() num JOptionPane. */
public class RegraNegocioException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
