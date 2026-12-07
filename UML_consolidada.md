# UML consolidada do XAVi

O diagrama mostra os tipos de primeiro nível usados na versão final. Foram selecionados os atributos e métodos que ajudam a entender como as partes do aplicativo se relacionam.

```mermaid
classDiagram
    direction TB

    class XaviApp {
        ~cadastrarCliente() Cliente
        ~criarBilhete() Bilhete
        ~procurarBilhete(Bilhete bilhete) Voo
        ~comprarBilhete()
    }

    class Cliente {
        -String nome
        -String sobrenome
        -int numeroRegistro
        -List~Compra~ compras
        +comprarBilhete(Bilhete bilhete) Compra
        +totalGastoCentavos() long
    }

    class Funcionario

    class Parente {
        +getFamiliar() Funcionario
    }

    class IPerfil {
        <<interface>>
        +calcularDesconto(Cliente cliente, LocalDate dataCompra) double
    }

    class PerfilRegular
    class PerfilParente

    class Compra {
        <<record>>
        +bilhete() Bilhete
        +dataCompra() LocalDate
        +centavosPagos() long
        +valorPago() double
    }

    class Bilhete {
        #List~Voo~ voos
        -boolean vendaConfirmada
        +incluirVoo(Voo voo)
        +verificarCompatibilidade(Voo voo) boolean
        +calcularPreco(LocalDate dataCompra) double
        ~calcularPrecoExato(LocalDate dataCompra) BigDecimal
        +responderDataChegada() LocalDate
    }

    class BilheteRegular
    class BilhetePromocional

    class Voo {
        -double precoBase
        -LocalDate data
        -int assentosVendidos
        +getCodigo() String
        +getAssentosDisponiveis() int
        +registrarVenda()
    }

    class Rota {
        -int codigo
        -String origem
        -String destino
        +getCodigo() int
    }

    class Cidades {
        <<enumeration>>
        SAO_PAULO
        RIO_DE_JANEIRO
        BELO_HORIZONTE
        PORTO_ALEGRE
        CAMPINAS
        +codigo() int
    }

    class CatalogoVoos {
        ~adicionar(Voo voo)
        ~procurar(String origem, String destino, LocalDate data) List~Voo~
        ~conexoesPara(Bilhete bilhete) List~Voo~
    }

    class GeradorBilhetes
    class Relatorios

    Cliente <|-- Funcionario
    Cliente <|-- Parente
    IPerfil <|.. PerfilRegular
    IPerfil <|.. PerfilParente
    Bilhete <|-- BilheteRegular
    BilheteRegular <|-- BilhetePromocional

    XaviApp --> "0..*" Cliente : cadastro
    XaviApp --> "0..*" Rota : rotas
    XaviApp --> "1" CatalogoVoos : catálogo após configuração
    XaviApp --> "1" Relatorios : relatórios
    Cliente --> "1" IPerfil : perfil
    Parente --> "1" Funcionario : familiar
    Cliente --> "0..*" Compra : histórico
    Compra --> "1" Bilhete : bilhete vendido
    Bilhete --> "0..*" Voo : trechos
    Voo --> "1" Rota : rota do voo
    CatalogoVoos --> "0..*" Voo : voos por data

    XaviApp ..> Bilhete : cria
    XaviApp ..> GeradorBilhetes : simula
    CatalogoVoos ..> Rota : gera voos para
    CatalogoVoos ..> Bilhete : usa a regra de conexão
    GeradorBilhetes ..> Bilhete : gera bilhetes de simulação
    GeradorBilhetes ..> Voo : cria voos simulados
    GeradorBilhetes ..> Rota : consulta
    Rota ..> Cidades : usa os códigos e nomes
    Relatorios ..> Cliente : consulta
    Relatorios ..> Compra : lê dados da venda
```

- `Cliente` aplica a regra do seu `IPerfil` e guarda o bilhete, a data e o valor pago em um registro `Compra`. O funcionário passa sua regra de desconto como uma expressão lambda ao construtor de `Cliente`, sem uma classe de perfil própria.
- `Bilhete` verifica as conexões. `BilheteRegular` aplica as regras de antecedência e `BilhetePromocional` reaproveita esse cálculo, dá o desconto adicional e limita a viagem a dois trechos. Voos e rotas podem ser compartilhados entre bilhetes, por isso as setas não indicam composição.
- `CatalogoVoos` organiza os voos por data para buscar opções diretas e itinerários com conexões. `GeradorBilhetes` cria bilhetes de simulação, que não ocupam lugares no catálogo nem entram no histórico de compras.
- `Relatorios` recebe os clientes e consulta os valores já registrados em cada compra, sem recalcular os descontos. `Rota` usa `Cidades` para obter nomes e códigos ao construir a rota, mas armazena a origem e o destino como texto.
- `Funcionario`, `CatalogoVoos` e `GeradorBilhetes` têm visibilidade de pacote. Os registros privados `XaviApp.Consulta` e `Relatorios.ClienteComGasto` são auxiliares internos de consulta e classificação, respectivamente.
