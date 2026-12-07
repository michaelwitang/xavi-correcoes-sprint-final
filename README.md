# XAVi | Prévia das correções da sprint final

Versão de revisão do projeto acadêmico XAVi, do Grupo 12. As quatro correções estão aplicadas sobre o código da `main` original no commit `f7a88e5`. Esta cópia é separada da entrega do grupo.

## O que mudou

- O bilhete calcula o preço usando a data da compra.
- A compra registra o valor efetivamente pago e o desconto é aplicado conforme o perfil do cliente.
- Os relatórios consultam o histórico de compras e usam a data do último trecho quando o filtro é por chegada.
- O recibo usa o valor da compra concluída, sem recalcular o desconto.

## Como rodar

Use o JDK 25. Na pasta do projeto, execute:

```sh
javac -encoding UTF-8 -d bin src/*.java
java -cp bin XaviApp
```

No menu, a opção 6 faz a compra e a opção 7 abre os relatórios.
