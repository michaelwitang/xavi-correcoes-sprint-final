# XAVi | Prévia integrada do Grupo 12

Versão de revisão do projeto acadêmico XAVi. A prévia parte do commit f7a88e5 da main original e reúne as correções do grupo em um repositório separado.

## Como rodar

Use o JDK 25. Na pasta do projeto, execute:

~~~sh
javac -encoding UTF-8 -d bin src/*.java
java -cp bin XaviApp
~~~

- Use a opção **1** para procurar voos diretos e a **2** para ver as 20 rotas.
- A opção **4** permite montar um bilhete e ver o preço sem ocupar assentos.
- Na opção **6**, escolha um cliente e o tipo de bilhete. Busque itinerários até o destino final ou escolha os voos trecho por trecho. O registro **1** já está cadastrado para demonstração.
- A opção **7** abre os sete relatórios. A **9** gera mil bilhetes de simulação, sem afetar as vendas nem ocupar lugares.

## Como as regras se encaixam

- O catálogo indexa os voos por dia. O gerador sorteia os primeiros 50 dias com chance de 80% por rota e dia e usa o mesmo método para completar a janela de 12 meses.
- Cada voo tem 150 assentos. O bilhete valida a cidade e a data da conexão, que pode ser no mesmo dia ou no seguinte.
- Para vários voos, o bilhete usa 60% do maior preço, 40% do segundo maior e 10% dos demais. O regular aplica a antecedência em relação ao primeiro embarque. O promocional reaproveita esse cálculo e tem limite de dois trechos.
- O perfil do cliente determina o desconto na compra. O histórico guarda a data e o valor pago em centavos. O recibo e os relatórios usam esse valor sem recalcular descontos.
