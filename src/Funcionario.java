class Funcionario extends Cliente {

    public Funcionario(String nome, String sobrenome, int numeroRegistro) {
        super(nome, sobrenome, numeroRegistro, (cliente, dataCompra) -> 0.90);
    }
}
