import java.time.LocalDate;

public record Compra(Bilhete bilhete, LocalDate dataCompra, long centavosPagos) {

    public double valorPago() {
        return centavosPagos / 100.0;
    }
}
