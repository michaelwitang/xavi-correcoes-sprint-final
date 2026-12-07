public class Rota{
    private int codigo;
    private String origem;
    private String destino;

    public Rota() {
    }

    public Rota(Cidades origem, Cidades destino) {
        rota(origem.codigo() * 100 + destino.codigo(), origem.name(), destino.name());
    }

    public int getCodigo() {
        return this.codigo;
    }
    public String getOrigem() {
        return this.origem;
    }
    public String getDestino() {
        return this.destino;
    }
    
    public void rota(int codigo, String origem, String destino){
        this.codigo = codigo;
        this.origem = origem;
        this.destino = destino;
    }




}