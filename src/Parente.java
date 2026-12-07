public class Parente extends Cliente {

    private final Funcionario familiar;

    public Parente(String nome, String sobrenome, int numeroRegistro, Funcionario familiar) {
        super(nome, sobrenome, numeroRegistro, new PerfilParente());
        if (familiar == null) {
            throw new IllegalArgumentException("Parente precisa de um funcionário.");
        }
        this.familiar = familiar;
    }

    public Funcionario getFamiliar() {
        return familiar;
    }
}
