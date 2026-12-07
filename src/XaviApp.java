import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Scanner;

public class XaviApp{

    Map<Integer, Voo> voos;
    Map<Integer, Cliente> clientes;
    Map<Integer, Rota> rotas;
    private final Scanner scanner = new Scanner(System.in);
    private final Relatorios relatorios = new Relatorios();

    int menuPrincipal(){
        System.out.println("== Menu Principal ==");
        System.out.println("1 - Procurar voo");
        System.out.println("2 - Gerar rotas");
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
        String origem = lerTexto("Origem (ex.: SAO_PAULO): ");
        String destino = lerTexto("Destino (ex.: RIO_DE_JANEIRO): ");
        LocalDate data = LocalDate.parse(lerTexto("Data (AAAA-MM-DD): "));

        for (Voo voo : voos.values()) {
            if (vooDisponivelPara(voo, origem, data)
                    && voo.getDestino().equalsIgnoreCase(destino)) {
                return voo;
            }
        }
        return null;
    }

    private boolean vooDisponivelPara(Voo voo, String origem, LocalDate data) {
        return voo.verificarDisponibilidade()
                && voo.getOrigem().equalsIgnoreCase(origem)
                && voo.getData().equals(data);
    }

    Voo procurarBilhete(String cidade, LocalDate data) {
        return procurarBilhete(cidade, data, null);
    }

    private Voo procurarBilhete(String cidade, LocalDate data, Bilhete bilhete) {
        List<Voo> compativeis = new ArrayList<>();

        for (Voo voo : voos.values()) {
            if (vooDisponivelPara(voo, cidade, data)
                    && (bilhete == null || !bilhete.contemVoo(voo))) {
                compativeis.add(voo);
            }
        }

        if (compativeis.isEmpty()) {
            IO.println("Nenhum voo compatível para " + cidade + " em " + data);
            return null;
        }

        IO.println("Voos saindo de " + cidade + " em " + data + ":");
        for (int i = 0; i < compativeis.size(); i++) {
            Voo voo = compativeis.get(i);
            int numero = i + 1;

            IO.println(numero + " - " + voo.getOrigem() + " -> " + voo.getDestino() + " | " + voo.getData() + " | R$ " + voo.getPrecoBase());
        }
        IO.println("0 - Encerrar bilhete");

        Voo escolhido = null;

        while (escolhido == null) {
            IO.print("Escolha o voo: ");
            if (!scanner.hasNextLine()) {
                return null;
            }

            String texto = scanner.nextLine().trim();

            try {
                int opcao = Integer.parseInt(texto);

                if (opcao == 0) {
                    return null;
                }

                if (opcao < 1 || opcao > compativeis.size()) {
                    IO.println("Opção inválida.");
                }

                if (opcao >= 1 && opcao <= compativeis.size()) {
                    int indice = opcao - 1;
                    escolhido = compativeis.get(indice);
                }
            } catch (NumberFormatException e) {
                IO.println("Digite o número de uma opção.");
            }
        }

        return escolhido;
    }
    // pedi ajuda para o copilot em relação ao valor fixo
    Map<Integer, Voo> gerarVoos(){
        Random sorteio = new Random();
        LocalDate hoje = LocalDate.now();
        for (Rota rota : rotas.values()) {

            // Repete para os próximos 50 dias.
            for (int dia = 0; dia < 50; dia++) {

                // Verifica se o voo será criado: 80% de chance.
                if (sorteio.nextDouble() < 0.80) {

                    // Calcula a data somando a quantidade de dias.
                    LocalDate data = hoje.plusDays(dia);

                    // Define um preço base fixo para o voo.
                    double precoBase = 300.0;
                    Voo voo = new Voo(precoBase, true, false, data, rota);
                    voos.put(voo.hashCode(), voo);
                }
            }
        }
        return voos;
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

        String continuar = "s";
        while (continuar.equalsIgnoreCase("s") && bilhete.aceitaMaisVoos()) {
            Voo anterior = bilhete.ultimoVoo();
            Voo voo;
            if (anterior == null) {
                voo = procurarVoo();
                if (voo == null) {
                    IO.println("Voo não encontrado!");
                }
            } else {
                voo = procurarBilhete(anterior.getDestino(), anterior.getData(), bilhete);
                if (voo == null) {
                    break;
                }
            }

            if (voo != null) {
                bilhete.incluirVoo(voo);
            }
            if (bilhete.aceitaMaisVoos()) {
                continuar = lerTexto("Deseja adicionar outro? (s/n): ");
            }
        }

        if (bilhete.ultimoVoo() == null) {
            return null;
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

        int opcao = Integer.parseInt(lerTexto("Escolha a rota: "));
        if (opcao < 1 || opcao > rotas.size()) return null;

        double preco = Double.parseDouble(lerTexto("Preço: ").replace(",", "."));
        if (!Double.isFinite(preco) || preco <= 0) return null;

        LocalDate data = LocalDate.parse(lerTexto("Data (AAAA-MM-DD): "));
        Voo voo = new Voo(preco, true, false, data, rotas.get(opcao - 1));
        voos.put(voo.hashCode(), voo);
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

        cliente.comprarBilhete(bilhete);
        double precoPago = cliente.calcularPrecoBilhete(bilhete, cliente.quantidade);
        IO.println("Compra realizada.");
        IO.println(bilhete.gerarRelatorio(precoPago));
    }

    private String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine().trim();
    }

    void config() {
        voos = new HashMap<>();
        clientes = new HashMap<>();
        rotas = gerarRotas();
        gerarVoos();

        LocalDate data = LocalDate.of(2026,12,12);
        Cliente cliente = new Cliente("Joao", "Joao", 1);
        clientes.put(cliente.responderNumeroRegistro(), cliente);

        Rota bhsp = rotas.get(Cidades.BELO_HORIZONTE.codigo()*100 + Cidades.SAO_PAULO.codigo());
        Rota parj = rotas.get(Cidades.PORTO_ALEGRE.codigo()*100 + Cidades.RIO_DE_JANEIRO.codigo());

        Voo voo = new Voo(800, true, false, data, bhsp);
        voos.put(voo.hashCode(), voo);
        voo = new Voo(500, true, false, data, parj);
        voos.put(voo.hashCode(), voo);
    }

     List<Bilhete> gerarBilhetes(){  
        Cidades[] cidades = Cidades.values();
        if (rotas == null) rotas = gerarRotas();
        List<Bilhete> bilhetes = new ArrayList<>();

        for (int i = 0; i < 1000; i++) {
            int qtdVoos;
            if (i < 500) qtdVoos = 1;
            else if (i < 800) qtdVoos = 2;
            else if (i < 900) qtdVoos = 3;
            else qtdVoos = 4;

            Bilhete bilhete = new Bilhete();
            Cidades origem = cidades[(int) (Math.random() * cidades.length)];
            LocalDate data = LocalDate.now().plusDays(1 + (int) (Math.random() * 365));

            for (int j = 0; j < qtdVoos; j++) {
                Cidades destino = cidades[(int) (Math.random() * cidades.length)];
                while (destino == origem) {
                    destino = cidades[(int) (Math.random() * cidades.length)];
                }

                Rota rota = rotas.get(origem.codigo() * 100 + destino.codigo());
                double preco = 200 + (int) (Math.random() * 1800);
                bilhete.incluirVoo(new Voo(preco, true, false, data, rota));

                origem = destino;
                data = data.plusDays((int) (Math.random() * 4));
            }
            bilhetes.add(bilhete);
        }
        return bilhetes;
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
                        IO.println(voo == null ? "Voo não encontrado!"
                                : voo.getOrigem() + " -> " + voo.getDestino()
                                + " | " + voo.getData() + " | R$ " + voo.getPrecoBase());
                    }
                    case 2 -> {
                        rotas = gerarRotas();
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
