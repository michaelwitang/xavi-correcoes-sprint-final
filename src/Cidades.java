public enum Cidades {
    SAO_PAULO(15),
    RIO_DE_JANEIRO(30),
    BELO_HORIZONTE(20),
    PORTO_ALEGRE(10),
    CAMPINAS(45);

    private final int codigo;

    Cidades(int codigo) {
        this.codigo = codigo;
    }

    public int codigo() {
        return codigo;
    }
}