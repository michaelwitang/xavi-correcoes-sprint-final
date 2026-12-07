//ia = copilot para corrigir os erros 

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Bilhete {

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
        return true;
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
        if (vendaConfirmada || voos.isEmpty()) {
            throw new IllegalStateException("O bilhete não pode ser comprado.");
        }
        for (Voo voo : voos) {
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
        Voo anterior = ultimoVoo();
        return anterior == null || anterior.getDestino().equals(voo.getOrigem());
    }

    public double calcularPreco() {
        return calcularPreco(LocalDate.now());
    }

    public double calcularPreco(LocalDate dataCompra) {
        double total = 0;
        for (Voo v : voos) {

            // Voo disponibiliza o preço pelo método getPrecoBase() antes era get preco

            total += v.getPrecoBase();
        }
        return total;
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
