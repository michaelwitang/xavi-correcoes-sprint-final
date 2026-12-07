import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Scanner;

public class XaviApp{

    private static final int DIAS_GERADOR = 50;
    private CatalogoVoos catalogo;
    Map<Integer, Cliente> clientes;
    Map<Integer, Rota> rotas;
    private final Scanner scanner = new Scanner(System.in);
    private final Relatorios relatorios = new Relatorios();

    int menuPrincipal(){
        System.out.println("== Menu Principal ==");
        System.out.println("1 - Procurar voo");
        System.out.println("2 - Listar rotas");
        System.out.println("3 - Cadastrar cliente");
        System.out.println("4 - Criar bilhete");
        System.out.println("9 - Simular geração de bilhetes");
        System.out.println("5 - Cadastrar voo");
        System.out.println("6 - Comprar bilhete");
        System.out.println("7 - Relatórios");
        System.out.println("8 - Sair");
        
        System.out.println("Escolha uma opção: ");
        int opcao = Integer.parseInt(scanner.nextLine());
        return opcao;
    }

    Voo procurarVoo(){
        Consulta consulta = lerConsulta();
        List<Voo> encontrados = catalogo.procurar(consulta.origem(), consulta.destino(), consulta.data());
        return escolherVoo(encontrados);
    }

    Voo procurarBilhete(Bilhete bilhete) {
        return escolherVoo(catalogo.conexoesPara(bilhete));
    }

    private Voo escolherVoo(List<Voo> encontrados) {
        if (encontrados.isEmpty()) {
            IO.println("Nenhum voo compatível.");
            return null;
        }
        for (int i = 0; i < encontrados.size(); i++) {
            IO.println((i + 1) + " - " + descreverVoo(encontrados.get(i)));
        }

        int opcao = escolherOpcao(encontrados.size());
        return opcao == 0 ? null : encontrados.get(opcao - 1);
    }

    private String descreverVoo(Voo voo) {
        return voo.getCodigo() + " | " + voo.getOrigem() + " -> " + voo.getDestino()
                + " | " + voo.getData() + " | R$ " + voo.getPrecoBase()
                + " | Vagas: " + voo.getAssentosDisponiveis();
    }

    private int escolherOpcao(int quantidade) {
        IO.println("0 - Voltar");
        while (true) {
            try {
                int opcao = Integer.parseInt(lerTexto("Escolha uma opção: "));
                if (opcao >= 0 && opcao <= quantidade) {
                    return opcao;
                }
            } catch (NumberFormatException e) {
                IO.println("Digite o número de uma opção.");
                continue;
            }
            IO.println("Opção inválida.");
        }
    }

    private record Consulta(String origem, String destino, LocalDate data) {}

    private Consulta lerConsulta() {
        String origem = lerTexto("Origem (ex.: SAO_PAULO): ");
        String destino = lerTexto("Destino (ex.: RIO_DE_JANEIRO): ");
        return new Consulta(origem, destino, lerDataDoVoo());
    }

    private LocalDate lerDataDoVoo() {
        LocalDate data = LocalDate.parse(lerTexto("Data (AAAA-MM-DD): "));
        LocalDate hoje = LocalDate.now();
        if (data.isBefore(hoje) || !data.isBefore(hoje.plusMonths(12))) {
            throw new IllegalArgumentException("A data do voo deve estar nos próximos 12 meses.");
        }
        return data;
    }

    void gerarVoos(){
        LocalDate hoje = LocalDate.now();
        Random sorteio = new Random();
        catalogo.gerar(rotas.values(), hoje, DIAS_GERADOR, sorteio);

        LocalDate inicio = hoje.plusDays(DIAS_GERADOR);
        int diasRestantes = (int) ChronoUnit.DAYS.between(inicio, hoje.plusMonths(12));
        catalogo.gerar(rotas.values(), inicio, diasRestantes, sorteio);
    }

    Map<Integer, Rota> gerarRotas(){
        Cidades[] c = Cidades.values();
        Map<Integer, Rota> rotas = new HashMap<>();

        for(int i=0; i<c.length-1; i++){
            for(int j=i+1; j<c.length; j++){
                Rota rota1 = new Rota(c[i], c[j]);
                Rota rota2 = new Rota(c[j], c[i]);
                rotas.put(rota1.getCodigo(), rota1);
                rotas.put(rota2.getCodigo(), rota2);
            }
        }
        return rotas;
    }

    Cliente cadastrarCliente(){
        int perfil = Integer.parseInt(lerTexto("Perfil (1 - Regular, 2 - Funcionário, 3 - Parente, 0 - Voltar): "));
        if (perfil == 0) return null;
        if (perfil < 1 || perfil > 3) {
            throw new IllegalArgumentException("Perfil inválido.");
        }

        String nome = lerTexto("Digite seu nome: ");
        String sobrenome = lerTexto("Digite seu sobrenome: ");
        int registro = Integer.parseInt(lerTexto("Digite seu registro: "));
        if (registro <= 0 || clientes.containsKey(registro)) {
            throw new IllegalArgumentException("Registro inválido ou já cadastrado.");
        }

        Cliente cliente = criarCliente(perfil, nome, sobrenome, registro);
        clientes.put(registro, cliente);
        return cliente;
    }

    private Cliente criarCliente(int perfil, String nome, String sobrenome, int registro) {
        return switch (perfil) {
            case 1 -> new Cliente(nome, sobrenome, registro);
            case 2 -> new Funcionario(nome, sobrenome, registro);
            case 3 -> new Parente(nome, sobrenome, registro, procurarFuncionario());
            default -> throw new IllegalArgumentException("Perfil inválido.");
        };
    }

    private Funcionario procurarFuncionario() {
        int registro = Integer.parseInt(lerTexto("Registro do funcionário: "));
        Cliente cliente = clientes.get(registro);
        if (cliente instanceof Funcionario funcionario) {
            return funcionario;
        }
        throw new IllegalArgumentException("Funcionário não encontrado.");
    }

    private Bilhete escolherTipoBilhete() {
        String opcao = lerTexto("Bilhete (1 - Regular, 2 - Promocional, 0 - Voltar): ");
        return switch (opcao) {
            case "1" -> new BilheteRegular();
            case "2" -> new BilhetePromocional();
            case "0" -> null;
            default -> throw new IllegalArgumentException("Tipo de bilhete inválido.");
        };
    }

    Bilhete criarBilhete(){
        Bilhete bilhete = escolherTipoBilhete();
        if (bilhete == null) {
            return null;
        }

        IO.println("1 - Buscar itinerário até o destino final");
        IO.println("2 - Montar bilhete trecho a trecho");
        return switch (escolherOpcao(2)) {
            case 1 -> montarPorItinerario(bilhete);
            case 2 -> montarPorTrechos(bilhete);
            default -> null;
        };
    }

    private Bilhete montarPorItinerario(Bilhete bilhete) {
        Consulta consulta = lerConsulta();
        List<List<Voo>> itinerarios = catalogo.itinerarios(
                consulta.origem(), consulta.destino(), consulta.data(), bilhete.limiteDeVoos());

        if (itinerarios.isEmpty()) {
            IO.println("Nenhum itinerário encontrado.");
            return null;
        }
        for (int i = 0; i < itinerarios.size(); i++) {
            IO.println((i + 1) + " - Itinerário");
            for (Voo voo : itinerarios.get(i)) {
                IO.println("    " + descreverVoo(voo));
            }
        }
        int opcao = escolherOpcao(itinerarios.size());
        if (opcao == 0) {
            return null;
        }

        for (Voo voo : itinerarios.get(opcao - 1)) {
            bilhete.incluirVoo(voo);
        }
        return bilhete;
    }

    private Bilhete montarPorTrechos(Bilhete bilhete) {
        Voo voo = procurarVoo();
        if (voo == null) {
            return null;
        }
        bilhete.incluirVoo(voo);

        while (bilhete.aceitaMaisVoos() && lerTexto("Deseja adicionar outro? (s/n): ").equalsIgnoreCase("s")) {
            Voo conexao = procurarBilhete(bilhete);
            if (conexao == null) {
                break;
            }
            bilhete.incluirVoo(conexao);
        }
        return bilhete;
    }

    Voo cadastrarVoo(){
        List<Rota> rotas = new ArrayList<>(this.rotas.values());
        if (rotas.isEmpty()) return null;

        for (int i = 0; i < rotas.size(); i++) {
            Rota rota = rotas.get(i);
            IO.println((i + 1) + " - " + rota.getOrigem() + " -> " + rota.getDestino());
        }

        int opcao = escolherOpcao(rotas.size());
        if (opcao == 0) return null;

        double preco = Double.parseDouble(lerTexto("Preço: ").replace(",", "."));
        if (!Double.isFinite(preco) || preco <= 0) return null;

        LocalDate data = lerDataDoVoo();
        Voo voo = new Voo(preco, true, false, data, rotas.get(opcao - 1));
        catalogo.adicionar(voo);
        return voo;
    }

    void comprarBilhete(){
        int registro = Integer.parseInt(lerTexto("Registro do cliente (0 para cadastrar): "));
        Cliente cliente = registro == 0 ? cadastrarCliente() : clientes.get(registro);
        if (cliente == null) {
            IO.println("Cliente não encontrado.");
            return;
        }

        Bilhete bilhete = criarBilhete();
        if (bilhete == null) return;

        Compra compra = cliente.comprarBilhete(bilhete);
        IO.println("Compra realizada.");
        IO.println(compra.bilhete().gerarRelatorio(compra.valorPago()));
    }

    private String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine().trim();
    }

    void config() {
        catalogo = new CatalogoVoos();
        clientes = new HashMap<>();
        rotas = gerarRotas();
        gerarVoos();

        Cliente cliente = new Cliente("Joao", "Joao", 1);
        clientes.put(cliente.responderNumeroRegistro(), cliente);
    }

    List<Bilhete> gerarBilhetes(){
        return GeradorBilhetes.gerar(rotas, LocalDate.now(), new Random());
    }

    void main(){            //aluno 2
        int opcao = 0;
        config();
        do {
            try {
                opcao = menuPrincipal();
                switch (opcao) {
                    case 1 -> {
                        Voo voo = procurarVoo();
                        if (voo != null) IO.println(descreverVoo(voo));
                    }
                    case 2 -> {
                        for (Rota rota : rotas.values()) {
                            IO.println(rota.getOrigem() + " -> " + rota.getDestino());
                        }
                    }
                    case 3 -> cadastrarCliente();
                    case 4 -> {
                        Bilhete bilhete = criarBilhete();
                        if (bilhete != null) IO.println(bilhete.gerarRelatorio());
                    }
                    case 9 -> IO.println("Bilhetes simulados: " + gerarBilhetes().size());
                    case 5 -> IO.println(cadastrarVoo() == null
                            ? "Voo não cadastrado." : "Voo cadastrado.");
                    case 6 -> comprarBilhete();
                    case 7 -> relatorios.menuRelatorios(clientes, scanner);
                    case 8 -> IO.println("Encerrando!");
                    default -> IO.println("Opção inválida");
                }
            } catch (IllegalArgumentException | DateTimeException | IllegalStateException e) {
                IO.println("Dados inválidos: " + e.getMessage());
            } catch (NoSuchElementException e) {
                break;
            }
        } while (opcao != 8);
    }
}
