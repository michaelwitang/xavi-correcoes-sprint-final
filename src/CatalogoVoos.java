import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

class CatalogoVoos {
    private static final double CHANCE_DE_VOO = 0.80;
    private static final double PRECO_BASE = 300.0;
    private final Map<LocalDate, List<Voo>> voosPorData = new HashMap<>();

    void adicionar(Voo voo) {
        voosPorData.computeIfAbsent(voo.getData(), data -> new ArrayList<>()).add(voo);
    }

    void gerar(Collection<Rota> rotas, LocalDate inicio, int dias, Random sorteio) {
        for (int dia = 0; dia < dias; dia++) {
            LocalDate data = inicio.plusDays(dia);
            for (Rota rota : rotas) {
                if (sorteio.nextDouble() < CHANCE_DE_VOO) {
                    adicionar(new Voo(PRECO_BASE, true, false, data, rota));
                }
            }
        }
    }

    List<Voo> procurar(String origem, String destino, LocalDate data) {
        List<Voo> encontrados = new ArrayList<>();
        for (Voo voo : voosPorData.getOrDefault(data, List.of())) {
            if (voo.verificarDisponibilidade()
                    && voo.getOrigem().equalsIgnoreCase(origem)
                    && (destino == null || voo.getDestino().equalsIgnoreCase(destino))) {
                encontrados.add(voo);
            }
        }
        return encontrados;
    }

    List<Voo> conexoesPara(Bilhete bilhete) {
        Voo ultimo = bilhete.ultimoVoo();
        if (ultimo == null) {
            return List.of();
        }

        List<Voo> conexoes = new ArrayList<>();
        for (Voo voo : candidatosParaConexao(ultimo)) {
            if (bilhete.verificarCompatibilidade(voo) && !bilhete.contemVoo(voo)) {
                conexoes.add(voo);
            }
        }
        return conexoes;
    }

    List<List<Voo>> itinerarios(String origem, String destino, LocalDate data, int maxTrechos) {
        List<List<Voo>> resultados = new ArrayList<>();
        if (maxTrechos < 1 || origem.equalsIgnoreCase(destino)) {
            return resultados;
        }

        List<Voo> percurso = new ArrayList<>();
        Set<String> cidadesVisitadas = new HashSet<>();
        cidadesVisitadas.add(origem.toUpperCase(Locale.ROOT));
        for (Voo primeiro : procurar(origem, null, data)) {
            completarItinerario(primeiro, destino, maxTrechos, percurso, cidadesVisitadas, resultados);
        }
        resultados.sort(Comparator.comparingInt(List::size));
        return resultados;
    }

    private List<Voo> candidatosParaConexao(Voo anterior) {
        String origem = anterior.getDestino();
        LocalDate data = anterior.getData();
        List<Voo> candidatos = new ArrayList<>();
        for (int dia = 0; dia <= Bilhete.DIAS_MAXIMOS_ENTRE_TRECHOS; dia++) {
            candidatos.addAll(procurar(origem, null, data.plusDays(dia)));
        }
        return candidatos;
    }

    private void completarItinerario(Voo voo, String destino, int maxTrechos, List<Voo> percurso,
                                     Set<String> cidadesVisitadas, List<List<Voo>> resultados) {
        String cidade = voo.getDestino().toUpperCase(Locale.ROOT);
        if (!cidadesVisitadas.add(cidade)) {
            return;
        }

        percurso.add(voo);
        if (voo.getDestino().equalsIgnoreCase(destino)) {
            resultados.add(List.copyOf(percurso));
        } else if (percurso.size() < maxTrechos) {
            for (Voo proximo : candidatosParaConexao(voo)) {
                if (Bilhete.conexaoValida(voo, proximo)) {
                    completarItinerario(proximo, destino, maxTrechos, percurso, cidadesVisitadas, resultados);
                }
            }
        }

        percurso.removeLast();
        cidadesVisitadas.remove(cidade);
    }
}
