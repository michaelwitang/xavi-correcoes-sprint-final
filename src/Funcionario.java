class Funcionario extends Cliente {

    public Funcionario(String nome, String sobrenome, int numeroRegistro) {
        super(nome, sobrenome, numeroRegistro);
    }

    @Override
    protected double calcularPrecoBilhete(Bilhete bilhete, int numeroBilhete) {
        return bilhete.calcularPrecoComDesconto(90);
    }
}