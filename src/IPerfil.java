import java.time.LocalDate;

public interface IPerfil {

    // O desconto é uma fração: 0.75 significa 75%.
    double calcularDesconto(Cliente cliente, LocalDate dataCompra);
}
