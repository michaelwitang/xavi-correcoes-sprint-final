import java.math.BigDecimal;
import java.time.LocalDate;

public class BilhetePromocional extends BilheteRegular {

    @Override
    int limiteDeVoos() {
        return 2;
    }

    @Override
    BigDecimal calcularPrecoExato(LocalDate dataCompra) {
        return super.calcularPrecoExato(dataCompra).multiply(new BigDecimal("0.80"));
    }

    @Override
    public void incluirVoo(Voo voo) {

        if (!aceitaMaisVoos()) {
            throw new IllegalArgumentException(
                "Bilhete promocional permite no máximo 2 voos"
            );
        }

        super.incluirVoo(voo);
    }
}
