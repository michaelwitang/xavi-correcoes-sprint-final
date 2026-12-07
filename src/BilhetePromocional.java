public class BilhetePromocional extends BilheteRegular {

    @Override
    public boolean aceitaMaisVoos() {
        return voos.size() < 2;
    }

    @Override
    public double calcularPreco() {
        return super.calcularPreco() * 0.8;
    }

    @Override
    public void incluirVoo(Voo voo) {

        if (!aceitaMaisVoos()) {
            throw new IllegalArgumentException(
                "Bilhete promocional permite no máximo 2 voos"
            );
        }

        super.incluirVoo(voo);
    }
}