//ia = antigravity (Neon) para corrigir os erros do meu ralatorio inicial e melhorar ele. 

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class Relatorios {

    private static final Locale LOCALE_BR = Locale.forLanguageTag("pt-BR");

    public <T> String relatorioOrdenado(
            Collection<T> dados,
            Comparator<T> comparador,
            int limite,
            Function<T, String> formatador) {
        if (dados == null) return "";
        return dados.stream()
            .filter(d -> d != null)
            .sorted(comparador)
            .limit(limite)
            .map(formatador)
            .collect(Collectors.joining("\n---\n"));
    }

    public <T> String relatorioFiltrado(
            Collection<T> dados,
            Predicate<T> condicao,
            Function<T, String> formatador) {
        if (dados == null) return "";
        return dados.stream()
            .filter(d -> d != null && condicao.test(d))
            .map(formatador)
            .collect(Collectors.joining("\n---\n"));
    }

    public <T> double totalizar(
            Collection<T> dados,
            Predicate<T> condicao,
            Function<T, Double> extratora) {
        if (dados == null) return 0.0;
        return dados.stream()
            .filter(d -> d != null && condicao.test(d))
            .mapToDouble(extratora::apply)
            .sum();
    }

    public String top5ClientesMaiorGasto(Collection<Cliente> clientes) {
        Comparator<Cliente> porMaiorGasto = Comparator
            .comparingDouble(Cliente::calcularTotalGasto).reversed()
            .thenComparingInt(Cliente::responderNumeroRegistro);

        String corpo = relatorioOrdenado(clientes, porMaiorGasto, 5, Cliente::produzirRelatorio);
        return corpo.isEmpty()
            ? "Nenhum cliente cadastrado."
            : "== Top 5 clientes com maior gasto ==\n" + corpo;
    }

    public String totalPorOrigem(Collection<Cliente> clientes, String cidadeOrigem) {
        if (cidadeOrigem == null || cidadeOrigem.isBlank()) return "Cidade inválida.";
        String origem = cidadeOrigem.trim().toUpperCase(Locale.ROOT);

        Predicate<Bilhete> daOrigem = b -> b.responderOrigem().equalsIgnoreCase(origem);
        double total = totalizar(bilhetesVendidos(clientes), daOrigem, Bilhete::calcularPreco);

        return String.format(LOCALE_BR, "Origem: %s | Valor total vendido: R$ %.2f", origem, total);
    }

    public String bilhetesChegandoEm(Collection<Cliente> clientes, String cidadeDestino, LocalDate dataChegada) {
        if (cidadeDestino == null || cidadeDestino.isBlank() || dataChegada == null) {
            return "Cidade ou data inválida.";
        }
        String destino = cidadeDestino.trim().toUpperCase(Locale.ROOT);

        Predicate<Bilhete> chegando = b -> b.responderDestino().equalsIgnoreCase(destino)
            && dataChegada.equals(b.voos.getLast().getData());

        String corpo = relatorioFiltrado(bilhetesVendidos(clientes), chegando, Bilhete::gerarRelatorio);
        return corpo.isEmpty()
            ? "Nenhum bilhete chegando em " + destino + " na data " + dataChegada + "."
            : "== Bilhetes chegando em " + destino + " em " + dataChegada + " ==\n" + corpo;
    }

    public String compararVendasEntreDatas(Collection<Cliente> clientes, LocalDate data1, LocalDate data2) {
        if (data1 == null || data2 == null) return "Datas inválidas.";

        List<Bilhete> bilhetes = bilhetesVendidos(clientes);
        double total1 = totalizar(bilhetes, b -> data1.equals(LocalDate.parse(b.responderData())), Bilhete::calcularPreco);
        double total2 = totalizar(bilhetes, b -> data2.equals(LocalDate.parse(b.responderData())), Bilhete::calcularPreco);

        String resultado = Math.abs(total1 - total2) < 0.005
            ? "Empate entre as duas datas."
            : "Maior valor vendido: " + (total1 > total2 ? data1 : data2) + ".";

        return String.format(
            LOCALE_BR,
            "Data %s: R$ %.2f%nData %s: R$ %.2f%n%s",
            data1, total1, data2, total2, resultado
        );
    }

    public void menuRelatorios(Map<Integer, Cliente> clientes, Scanner scanner) {
        Collection<Cliente> lista = clientes == null ? List.of() : clientes.values();
        int opcao = -1;
        do {
            System.out.println("\n== Relatórios XAVi ==");
            System.out.println("1 - Top 5 clientes com maior gasto");
            System.out.println("2 - Valor total de bilhetes por cidade de origem");
            System.out.println("3 - Bilhetes chegando a uma cidade em uma data");
            System.out.println("4 - Comparar valor vendido entre duas datas");
            System.out.println("0 - Voltar");
            System.out.print("Escolha uma opção: ");
            if (!scanner.hasNextLine()) return;

            try {
                opcao = Integer.parseInt(scanner.nextLine().trim());
                switch (opcao) {
                    case 1 -> System.out.println(top5ClientesMaiorGasto(lista));
                    case 2 -> System.out.println(totalPorOrigem(lista, escolherCidade(scanner, "Origem")));
                    case 3 -> System.out.println(bilhetesChegandoEm(
                        lista,
                        escolherCidade(scanner, "Destino"),
                        lerData(scanner, "Data de chegada (AAAA-MM-DD): ")
                    ));
                    case 4 -> System.out.println(compararVendasEntreDatas(
                        lista,
                        lerData(scanner, "Primeira data (AAAA-MM-DD): "),
                        lerData(scanner, "Segunda data (AAAA-MM-DD): ")
                    ));
                    case 0 -> System.out.println("Voltando ao menu principal...");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (IllegalArgumentException | DateTimeException e) {
                System.out.println("Entrada inválida: " + e.getMessage());
            }
        } while (opcao != 0);
    }

    private List<Bilhete> bilhetesVendidos(Collection<Cliente> clientes) {
        if (clientes == null) return List.of();
        return clientes.stream()
            .filter(c -> c != null && c.bilhetes != null)
            .flatMap(c -> c.bilhetes.stream())
            .filter(b -> b != null && !b.voos.isEmpty())
            .toList();
    }

    private String escolherCidade(Scanner scanner, String rotulo) {
        Cidades[] cidades = Cidades.values();
        System.out.println(rotulo + ":");
        for (int i = 0; i < cidades.length; i++) {
            System.out.println((i + 1) + " - " + cidades[i].name());
        }
        System.out.print("Número ou nome da cidade: ");
        String entrada = scanner.nextLine().trim();
        if (entrada.matches("\\d+")) {
            int idx = Integer.parseInt(entrada) - 1;
            if (idx < 0 || idx >= cidades.length) throw new IllegalArgumentException("Cidade inválida.");
            return cidades[idx].name();
        }
        return Cidades.valueOf(entrada.toUpperCase(Locale.ROOT)).name();
    }

    private LocalDate lerData(Scanner scanner, String mensagem) {
        System.out.print(mensagem);
        return LocalDate.parse(scanner.nextLine().trim());
    }
}
