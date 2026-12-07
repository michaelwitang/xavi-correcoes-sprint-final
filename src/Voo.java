import java.time.LocalDate;

public class Voo {
    private static final int CAPACIDADE = 150;

    private double precoBase;
    private boolean disponivel;
    private int assentosVendidos;
    private LocalDate data;
    private Rota rota;

    public Voo(double precoBase, boolean disponivel, boolean vendido, LocalDate data, Rota rota){
        this.precoBase = precoBase;
        this.disponivel = disponivel;
        this.assentosVendidos = vendido ? CAPACIDADE : 0;
        this.data = data;
        this.rota = rota;
    }

    public double getPrecoBase(){
        return precoBase;
    }

    public int getAssentosDisponiveis() {
        return disponivel ? CAPACIDADE - assentosVendidos : 0;
    }

    public boolean verificarDisponibilidade(){
        return getAssentosDisponiveis() > 0;
    }

    public void registrarVenda(){
        if (!verificarDisponibilidade()) {
            throw new IllegalStateException("Voo sem assentos disponíveis.");
        }
        assentosVendidos++;
    }

    public String getCodigo() {
        return "XAV" + rota.getCodigo();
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
