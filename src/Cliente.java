import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class Cliente {

    private final String nome;
    private final String sobrenome;
    private final int numeroRegistro;
    private final IPerfil perfil;
    private final List<Compra> compras = new ArrayList<>();

    public Cliente(String nome, String sobrenome, int numeroRegistro) {
        this(nome, sobrenome, numeroRegistro, new PerfilRegular());
    }

    public Cliente(String nome, String sobrenome, int numeroRegistro, IPerfil perfil) {
        this.nome = nome;
        this.sobrenome = sobrenome;
        this.numeroRegistro = numeroRegistro;
        this.perfil = perfil;
    }

    public Compra comprarBilhete(Bilhete bilhete) {
        return comprarBilhete(bilhete, LocalDate.now());
    }

    Compra comprarBilhete(Bilhete bilhete, LocalDate dataCompra) {
        if (bilhete == null) {
            throw new IllegalArgumentException("Bilhete inválido.");
        }

        if (dataCompra == null) {
            throw new IllegalArgumentException("Data da compra inválida.");
        }

        BigDecimal preco = bilhete.calcularPrecoExato(dataCompra);
        BigDecimal desconto = BigDecimal.valueOf(perfil.calcularDesconto(this, dataCompra));
        BigDecimal valorPago = preco.multiply(BigDecimal.ONE.subtract(desconto));
        long centavosPagos;
        try {
            centavosPagos = valorPago.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Valor da compra fora do limite.", e);
        }
        Compra compra = new Compra(bilhete, dataCompra, centavosPagos);

        bilhete.confirmarVenda(dataCompra);
        compras.add(compra);
        return compra;
    }

    public List<Compra> getCompras() {
        return List.copyOf(compras);
    }

    Stream<Compra> fluxoDeCompras() {
        return compras.stream();
    }

    public int quantidadeCompras() {
        return compras.size();
    }

    public int contarBilhetesNoAno(int ano) {
        int quantidade = 0;
        for (Compra compra : compras) {
            if (compra.dataCompra().getYear() == ano) {
                quantidade++;
            }
        }
        return quantidade;
    }

    public long totalGastoCentavos() {
        long total = 0;
        for (Compra compra : compras) {
            total += compra.centavosPagos();
        }
        return total;
    }

    public double calcularTotalGasto() {
        return totalGastoCentavos() / 100.0;
    }

    public String produzirRelatorio() {
        return produzirRelatorio(totalGastoCentavos());
    }

    String produzirRelatorio(long totalCentavos) {
        return "Cliente: " + nome + " " + sobrenome
                + "\nRegistro: " + numeroRegistro
                + "\nBilhetes comprados: " + quantidadeCompras()
                + "\nTotal gasto: R$ " + String.format("%.2f", totalCentavos / 100.0);
    }

    public int responderNumeroRegistro() {
        return numeroRegistro;
    }
}
