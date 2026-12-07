import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class BilheteRegular extends Bilhete{

    @Override
    public double calcularPreco() {

        double total = 0;

        LocalDate hoje = LocalDate.now();

        for (Voo v : voos) {

            double preco = v.getPrecoBase();

            long dias = ChronoUnit.DAYS.between(
                hoje, v.getData()
            );

            if (dias >= 120) {
                preco *= 0.92;

            } else if (dias >= 90) {
                preco *= 0.95;

            } else if (dias < 7) {
                preco *= 1.1;
            }

            total += preco;
        }

        return total;
    }
}