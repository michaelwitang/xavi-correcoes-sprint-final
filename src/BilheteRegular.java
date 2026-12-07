import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class BilheteRegular extends Bilhete {

    @Override
    BigDecimal calcularPrecoExato(LocalDate dataCompra) {
        BigDecimal preco = super.calcularPrecoExato(dataCompra);
        if (voos.isEmpty()) {
            return preco;
        }

        long dias = ChronoUnit.DAYS.between(dataCompra, voos.get(0).getData());
        if (dias >= 120) {
            return preco.multiply(new BigDecimal("0.92"));
        }
        if (dias >= 90) {
            return preco.multiply(new BigDecimal("0.95"));
        }
        if (dias < 7) {
            return preco.multiply(new BigDecimal("1.10"));
        }
        return preco;
    }
}
