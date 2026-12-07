import java.time.LocalDate;

public class PerfilParente implements IPerfil {

    @Override
    public double calcularDesconto(Cliente cliente, LocalDate dataCompra) {
        int quantidade = cliente.contarBilhetesNoAno(dataCompra.getYear());
        return quantidade < 2 ? 0.75 : 0;
    }
}
