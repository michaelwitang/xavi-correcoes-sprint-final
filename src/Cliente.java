import java.util.List;
import java.time.LocalDate;
import java.util.ArrayList;

public class Cliente {

    String nome;
    String sobrenome;
    int numeroRegistro;
    int quantidade = 0;
    double total = 0;
    List<Bilhete> bilhetes = new ArrayList<>();
    List<LocalDate> datasCompra = new ArrayList<>();
    List<Double> descontos = new ArrayList<>();
    IPerfil perfil;

    public Cliente(String nome, String sobrenome, int numeroRegistro){
        this.nome = nome;
        this.sobrenome = sobrenome;
        this.numeroRegistro = numeroRegistro;
    }
    
    public Cliente(String nome, String sobrenome, int numeroRegistro, IPerfil perfil){
        this.nome = nome;
        this.sobrenome = sobrenome;
        this.numeroRegistro = numeroRegistro;
        this.perfil = perfil;
    }

    public void comprarBilhete(Bilhete bilhete){
        if (bilhete == null) throw new IllegalArgumentException("Bilhete inválido.");
        bilhete.confirmarVenda();

        double desconto = 0;
        if (perfil != null) {
            desconto = perfil.calcularDesconto(this, LocalDate.now());
        }

        bilhetes.add(bilhete);
        datasCompra.add(LocalDate.now());
        descontos.add(desconto);
        quantidade = bilhetes.size();
    }

    public int contarBilhetesNoAno(int ano){
        int contador = 0;
        for (int i = 0; i < datasCompra.size(); i++) {
            if (datasCompra.get(i).getYear() == ano) {
                contador++;
            }
        }
        return contador;
    }

    public double calcularTotalGasto(){
        total = 0;
        for (int i = 0; i < bilhetes.size(); i++){
            total += calcularPrecoBilhete(bilhetes.get(i), i + 1);
        }
        return total;
    }

    protected double calcularPrecoBilhete(Bilhete bilhete, int numeroBilhete){
        if (numeroBilhete % 5 == 0){
            return bilhete.calcularPrecoComDesconto(13);
        }
        return bilhete.calcularPreco();
    }

    public String produzirRelatorio(){
        String relatorio = "Cliente: " + nome + " " + sobrenome + 
            "\nRegistro: " + numeroRegistro + 
            "\nBilhetes comprados: " + quantidade +
            "\nTotal gasto: R$" + calcularTotalGasto();

        return relatorio;
    }

    public int responderNumeroRegistro(){
        return numeroRegistro;
    }
}
