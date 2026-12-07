# XAVi — Xulambs Agência de Viagens

Trabalho de Programação Modular do Grupo 12. O aplicativo de terminal mantém um catálogo de voos, monta bilhetes, registra compras e gera relatórios de venda.

## Como executar

É necessário o **JDK 25**. Não há dependências externas. Execute os comandos abaixo na raiz do projeto.

~~~sh
javac -encoding UTF-8 -d bin src/*.java
java -cp bin XaviApp
~~~

Os dados ficam em memória apenas durante a execução. Informe as datas no formato AAAA-MM-DD.

## Menu principal

| Opção | Ação |
| --- | --- |
| 1 | Buscar voos diretos por origem, destino e data |
| 2 | Listar as 20 rotas entre as cinco cidades |
| 3 | Cadastrar cliente regular, funcionário ou parente |
| 4 | Montar um bilhete e consultar o preço sem ocupar assentos |
| 5 | Cadastrar um voo em uma rota existente |
| 6 | Comprar um bilhete e emitir o recibo |
| 7 | Abrir o menu de relatórios |
| 8 | Sair |
| 9 | Simular mil bilhetes sem registrar vendas |

Para experimentar uma compra, use o cliente de demonstração com **registro 1**. A opção 6 permite buscar um itinerário até o destino final ou selecionar cada trecho. Se não houver voo na data escolhida, cadastre um pela opção 5 e tente novamente.

O menu de relatórios mostra o ranking de gastos, o valor vendido por origem, os bilhetes de chegada por cidade e data e a comparação das vendas em duas datas. Também inclui os dados e as compras de um cliente, a listagem de bilhetes vendidos por origem e a arrecadação com a comissão de 6%.

## Regras de negócio

- O catálogo cobre os próximos 12 meses. Na janela inicial de 50 dias, a chance de gerar um voo é de 80% por rota e dia. O mesmo sorteio preenche o restante do período.
- Cada voo tem 150 assentos. Uma conexão precisa sair da cidade de chegada do trecho anterior, no mesmo dia ou no dia seguinte. Só a confirmação da compra ocupa assentos.
- Um bilhete de trecho único usa o preço base do voo. Com vários trechos, o preço usa 60% do voo mais caro, 40% do segundo mais caro e 10% de cada trecho restante. O bilhete regular usa a antecedência do primeiro embarque. São 8% de desconto a partir de 120 dias, 5% de 90 a 119 dias e 10% de acréscimo abaixo de sete dias. O promocional aplica mais 20% de desconto e aceita até dois trechos.
- O perfil define o desconto de compra. Funcionários têm 90%, parentes têm 75% nas duas primeiras compras de cada ano e clientes regulares têm 13% a cada quinta compra. A compra guarda o valor final em centavos para que o recibo e os relatórios consultem o mesmo valor.

O [diagrama de classes](UML_consolidada.md) mostra como o aplicativo, o catálogo, as regras de compra e os relatórios se conectam.
