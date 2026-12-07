//ia = copilot para corrigir os erros 

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Bilhete {
    static final int DIAS_MAXIMOS_ENTRE_TRECHOS = 1;
    private static final BigDecimal PESO_MAIOR = new BigDecimal("0.60");
    private static final BigDecimal PESO_SEGUNDO = new BigDecimal("0.40");
    private static final BigDecimal PESO_DEMAIS = new BigDecimal("0.10");

    // Lista os voos que fazem parte deste bilhete.

    protected final List<Voo> voos = new ArrayList<>();
    private boolean vendaConfirmada;

    public void incluirVoo(Voo voo) {
        if (vendaConfirmada) {
            throw new IllegalStateException("Bilhete já comprado.");
        }
        if (voo.verificarDisponibilidade() && !contemVoo(voo)
                && verificarCompatibilidade(voo)) {
            voos.add(voo);
        }
    }

    public boolean aceitaMaisVoos() {
        return voos.size() < limiteDeVoos();
    }

    int limiteDeVoos() {
        return Integer.MAX_VALUE;
    }

    boolean contemVoo(Voo voo) {
        return voos.contains(voo);
    }

    Voo ultimoVoo() {
        if (voos.isEmpty()) {
            return null;
        }
        return voos.get(voos.size() - 1);
    }

    void confirmarVenda() {
        confirmarVenda(LocalDate.now());
    }

    void confirmarVenda(LocalDate dataCompra) {
        if (vendaConfirmada || voos.isEmpty()) {
            throw new IllegalStateException("O bilhete não pode ser comprado.");
        }
        for (Voo voo : voos) {
            if (voo.getData().isBefore(dataCompra)) {
                throw new IllegalStateException("Não é possível comprar um voo que já partiu.");
            }
            if (!voo.verificarDisponibilidade()) {
                throw new IllegalStateException("Um dos voos não está mais disponível.");
            }
        }
        for (Voo voo : voos) {
            voo.registrarVenda();
        }
        vendaConfirmada = true;
    }

    public boolean verificarCompatibilidade(Voo voo) {
        return conexaoValida(ultimoVoo(), voo);
    }

    static boolean conexaoValida(Voo anterior, Voo proximo) {
        if (anterior == null) {
            return true;
        }
        LocalDate dataAnterior = anterior.getData();
        LocalDate dataProxima = proximo.getData();
        return anterior.getDestino().equals(proximo.getOrigem())
                && !dataProxima.isBefore(dataAnterior)
                && !dataProxima.isAfter(dataAnterior.plusDays(DIAS_MAXIMOS_ENTRE_TRECHOS));
    }

    public double calcularPreco() {
        return calcularPreco(LocalDate.now());
    }

    public double calcularPreco(LocalDate dataCompra) {
        return calcularPrecoExato(dataCompra).doubleValue();
    }

    BigDecimal calcularPrecoExato(LocalDate dataCompra) {
        if (voos.isEmpty()) {
            return BigDecimal.ZERO;
        }
        if (voos.size() == 1) {
            return BigDecimal.valueOf(voos.getFirst().getPrecoBase());
        }

        BigDecimal primeiro = BigDecimal.valueOf(voos.get(0).getPrecoBase());
        BigDecimal segundo = BigDecimal.valueOf(voos.get(1).getPrecoBase());
        BigDecimal maior = primeiro.max(segundo);
        BigDecimal segundoMaior = primeiro.min(segundo);
        BigDecimal somaDosDemais = BigDecimal.ZERO;

        for (int i = 2; i < voos.size(); i++) {
            BigDecimal preco = BigDecimal.valueOf(voos.get(i).getPrecoBase());
            if (preco.compareTo(maior) > 0) {
                somaDosDemais = somaDosDemais.add(segundoMaior);
                segundoMaior = maior;
                maior = preco;
            } else if (preco.compareTo(segundoMaior) > 0) {
                somaDosDemais = somaDosDemais.add(segundoMaior);
                segundoMaior = preco;
            } else {
                somaDosDemais = somaDosDemais.add(preco);
            }
        }

        return maior.multiply(PESO_MAIOR)
                .add(segundoMaior.multiply(PESO_SEGUNDO))
                .add(somaDosDemais.multiply(PESO_DEMAIS));
    }

    public String responderOrigem() {
        return voos.get(0).getOrigem();
    }

    public String responderDestino() {
        return voos.get(voos.size() - 1).getDestino();
    }

    public String responderData() {

        // A data é LocalDate em Voo; toString() a transforma em texto.

        return voos.get(0).getData().toString();
    }

    public LocalDate responderDataChegada() {
        return ultimoVoo().getData();
    }

    public String gerarRelatorio() {
        return gerarRelatorio(calcularPreco());
    }

    public String gerarRelatorio(double total) {

        // Monta o relatório com os dados já disponíveis em cada Voo.

        StringBuilder texto = new StringBuilder();
        for (Voo v : voos) {
            texto.append("Voo: ")
                    .append(v.getOrigem()+" -> ")
                    .append(v.getDestino()+" | Data: ")
                    .append(v.getData()+" | Preço: ")
                    .append(v.getPrecoBase()+"\n");
        }
        return texto.append("Total: ").append(String.format("%.2f", total)).toString();
    }
}
