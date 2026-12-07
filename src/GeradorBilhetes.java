import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

class GeradorBilhetes {

    private static final List<Integer> BILHETES_POR_QUANTIDADE_DE_VOOS = List.of(500, 300, 100, 100);
    private static final int DIAS_SIMULADOS = 50;

    static List<Bilhete> gerar(Map<Integer, Rota> rotas, LocalDate hoje, Random sorteio) {
        List<Bilhete> bilhetes = new ArrayList<>(1000);
        Cidades[] cidades = Cidades.values();
        LocalDate ultimoDia = hoje.plusDays(DIAS_SIMULADOS - 1);

        for (int i = 0; i < BILHETES_POR_QUANTIDADE_DE_VOOS.size(); i++) {
            int quantidadeVoos = i + 1;
            int quantidadeBilhetes = BILHETES_POR_QUANTIDADE_DE_VOOS.get(i);
            for (int j = 0; j < quantidadeBilhetes; j++) {
                Bilhete bilhete = new Bilhete();
                Cidades origem = cidades[sorteio.nextInt(cidades.length)];
                LocalDate data = hoje.plusDays(sorteio.nextInt(DIAS_SIMULADOS));

                for (int trecho = 0; trecho < quantidadeVoos; trecho++) {
                    Cidades destino;
                    do {
                        destino = cidades[sorteio.nextInt(cidades.length)];
                    } while (destino == origem);

                    Rota rota = rotas.get(Rota.codigoPara(origem, destino));
                    if (rota == null) {
                        throw new IllegalArgumentException("Rota não cadastrada: " + origem + " -> " + destino);
                    }
                    double preco = 200 + sorteio.nextInt(1800);
                    bilhete.incluirVoo(new Voo(preco, true, false, data, rota));

                    origem = destino;
                    if (trecho + 1 < quantidadeVoos && data.isBefore(ultimoDia)) {
                        int diasRestantes = (int) ChronoUnit.DAYS.between(data, ultimoDia);
                        int esperaMaxima = Math.min(diasRestantes, Bilhete.DIAS_MAXIMOS_ENTRE_TRECHOS);
                        data = data.plusDays(sorteio.nextInt(esperaMaxima + 1));
                    }
                }
                bilhetes.add(bilhete);
            }
        }
        return bilhetes;
    }
}
