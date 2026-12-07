import java.time.LocalDate;

public class PerfilRegular implements IPerfil {

    @Override
    public double calcularDesconto(Cliente cliente, LocalDate dataCompra) {
        int numeroDaCompra = cliente.quantidadeCompras() + 1;
        if (numeroDaCompra % 5 == 0) {
            return 0.13;
        }
        return 0.0;
    }
}
