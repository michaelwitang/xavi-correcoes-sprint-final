import java.time.LocalDate;

public class Parente extends Cliente implements IPerfil {

    private static final double DESCONTO = 0.75;
    private static final int LIMITE_POR_ANO = 2;

    private final Cliente familiar;

    public Parente(String nome, String sobrenome, int numeroRegistro, Cliente familiar) {
        super(nome, sobrenome, numeroRegistro);
        if (familiar == null) {
            throw new IllegalArgumentException("Parente precisa de um funcionario.");
        }
        this.familiar = familiar;

        this.perfil = this;
    }

    public Cliente getFamiliar() {
        return familiar;
    }

    @Override
    public double calcularDesconto(Cliente cliente, LocalDate dataCompra) {
        int comprados = cliente.contarBilhetesNoAno(dataCompra.getYear());

        if (comprados < LIMITE_POR_ANO) {
            return DESCONTO;
        }
        return 0;
    }
}