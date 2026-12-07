import java.time.LocalDate;

public class Voo {
    private double precoBase;
    private boolean disponivel;
    private boolean vendido;
    private LocalDate data;
    private Rota rota;

    public Voo(double precoBase, boolean disponivel, boolean vendido, LocalDate data, Rota rota){
        this.precoBase = precoBase;
        this.disponivel = disponivel;
        this.vendido = vendido;
        this.data = data;
        this.rota = rota;
    }

    public double getPrecoBase(){
        return precoBase;
    }

    public boolean verificarDisponibilidade(){
        return disponivel && !vendido;
    }

    public void registrarVenda(){
        this.vendido = true;
    }

    public String getOrigem(){
        return rota.getOrigem();
    }

    public String getDestino(){
        return rota.getDestino();
    }

    public LocalDate getData(){
        return data;
    }

    @Override
    public String toString() {
        return super.toString();
    }
}
