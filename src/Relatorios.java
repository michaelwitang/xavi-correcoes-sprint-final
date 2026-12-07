//ia = antigravity (Neon) para corrigir os erros do meu ralatorio inicial e melhorar ele.

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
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
    private static final int PERCENTUAL_COMISSAO = 6;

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

    public String top5ClientesMaiorGasto(Collection<Cliente> clientes) {
        Comparator<Cliente> porMaiorGasto = Comparator
            .comparingLong(Cliente::totalGastoCentavos).reversed()
            .thenComparingInt(Cliente::responderNumeroRegistro);

        String corpo = relatorioOrdenado(clientes, porMaiorGasto, 5, Cliente::produzirRelatorio);
        return corpo.isEmpty()
            ? "Nenhum cliente cadastrado."
            : "== Top 5 clientes com maior gasto ==\n" + corpo;
    }

    public String totalPorOrigem(Collection<Cliente> clientes, String cidadeOrigem) {
        if (cidadeOrigem == null || cidadeOrigem.isBlank()) return "Cidade inválida.";
        String origem = cidadeOrigem.trim().toUpperCase(Locale.ROOT);
        long total = totalizar(comprasDosClientes(clientes), daOrigem(origem));
        return "Origem: " + origem + " | Valor total vendido: " + dinheiro(total);
    }

    public String bilhetesChegandoEm(Collection<Cliente> clientes, String cidadeDestino, LocalDate dataChegada) {
        if (cidadeDestino == null || cidadeDestino.isBlank() || dataChegada == null) {
            return "Cidade ou data inválida.";
        }
        String destino = cidadeDestino.trim().toUpperCase(Locale.ROOT);
        Predicate<Compra> chegando = compra -> compra.bilhete().responderDestino().equalsIgnoreCase(destino)
            && dataChegada.equals(compra.bilhete().responderDataChegada());

        String corpo = relatorioFiltrado(comprasDosClientes(clientes), chegando, this::formatarCompra);
        return corpo.isEmpty()
            ? "Nenhum bilhete chegando em " + destino + " na data " + dataChegada + "."
            : "== Bilhetes chegando em " + destino + " em " + dataChegada + " ==\n" + corpo;
    }

    public String compararVendasEntreDatas(Collection<Cliente> clientes, LocalDate data1, LocalDate data2) {
        if (data1 == null || data2 == null) return "Datas inválidas.";

        List<Compra> compras = comprasDosClientes(clientes);
        long total1 = totalizar(compras, compra -> data1.equals(compra.dataCompra()));
        long total2 = totalizar(compras, compra -> data2.equals(compra.dataCompra()));
        String resultado = total1 == total2
            ? "Empate entre as duas datas."
            : "Maior valor vendido: " + (total1 > total2 ? data1 : data2) + ".";

        return "Data " + data1 + ": " + dinheiro(total1) + "\n"
            + "Data " + data2 + ": " + dinheiro(total2) + "\n" + resultado;
    }

    public String relatorioCliente(Cliente cliente) {
        if (cliente == null) return "Cliente não encontrado.";
        String compras = relatorioFiltrado(cliente.getCompras(), compra -> true, this::formatarCompra);
        return cliente.produzirRelatorio() + "\n"
            + (compras.isEmpty() ? "Nenhum bilhete comprado." : compras);
    }

    public String bilhetesVendidosPorOrigem(Collection<Cliente> clientes, String cidadeOrigem) {
        if (cidadeOrigem == null || cidadeOrigem.isBlank()) return "Cidade inválida.";
        String origem = cidadeOrigem.trim().toUpperCase(Locale.ROOT);
        String corpo = relatorioFiltrado(comprasDosClientes(clientes), daOrigem(origem), this::formatarCompra);
        return corpo.isEmpty()
            ? "Nenhum bilhete vendido a partir de " + origem + "."
            : "== Bilhetes vendidos a partir de " + origem + " ==\n" + corpo;
    }

    public String arrecadacaoEComissao(Collection<Cliente> clientes) {
        long arrecadado = totalizar(comprasDosClientes(clientes), compra -> true);
        long comissao = arrecadado / 100 * PERCENTUAL_COMISSAO
            + (arrecadado % 100 * PERCENTUAL_COMISSAO + 50) / 100;
        return "Total arrecadado: " + dinheiro(arrecadado) + "\n"
            + "Comissão (" + PERCENTUAL_COMISSAO + "%): " + dinheiro(comissao);
    }

    public void menuRelatorios(Map<Integer, Cliente> clientes, Scanner scanner) {
        Map<Integer, Cliente> cadastrados = clientes == null ? Map.of() : clientes;
        Collection<Cliente> lista = cadastrados.values();
        int opcao = -1;
        do {
            System.out.println("\n== Relatórios XAVi ==");
            System.out.println("1 - Top 5 clientes com maior gasto");
            System.out.println("2 - Valor total de bilhetes por cidade de origem");
            System.out.println("3 - Bilhetes chegando a uma cidade em uma data");
            System.out.println("4 - Comparar valor vendido entre duas datas");
            System.out.println("5 - Dados e bilhetes de um cliente");
            System.out.println("6 - Listar bilhetes vendidos por cidade de origem");
            System.out.println("7 - Arrecadação e comissão da agência");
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
                        lerData(scanner, "Primeira data de compra (AAAA-MM-DD): "),
                        lerData(scanner, "Segunda data de compra (AAAA-MM-DD): ")
                    ));
                    case 5 -> {
                        System.out.print("Registro do cliente: ");
                        int registro = Integer.parseInt(scanner.nextLine().trim());
                        System.out.println(relatorioCliente(cadastrados.get(registro)));
                    }
                    case 6 -> System.out.println(bilhetesVendidosPorOrigem(lista, escolherCidade(scanner, "Origem")));
                    case 7 -> System.out.println(arrecadacaoEComissao(lista));
                    case 0 -> System.out.println("Voltando ao menu principal...");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (IllegalArgumentException | DateTimeException e) {
                System.out.println("Entrada inválida: " + e.getMessage());
            }
        } while (opcao != 0);
    }

    private List<Compra> comprasDosClientes(Collection<Cliente> clientes) {
        List<Compra> compras = new ArrayList<>();
        if (clientes != null) {
            for (Cliente cliente : clientes) {
                if (cliente != null) compras.addAll(cliente.getCompras());
            }
        }
        return compras;
    }

    private long totalizar(List<Compra> compras, Predicate<Compra> condicao) {
        long total = 0;
        for (Compra compra : compras) {
            if (condicao.test(compra)) total += compra.centavosPagos();
        }
        return total;
    }

    private Predicate<Compra> daOrigem(String origem) {
        return compra -> compra.bilhete().responderOrigem().equalsIgnoreCase(origem);
    }

    private String formatarCompra(Compra compra) {
        return "Data da compra: " + compra.dataCompra() + "\n"
            + compra.bilhete().gerarRelatorio(compra.valorPago());
    }

    private String dinheiro(long centavos) {
        return String.format(LOCALE_BR, "R$ %.2f", BigDecimal.valueOf(centavos, 2));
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
