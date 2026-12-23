# FoodJava

Aplicação desktop para gerenciar pedidos de um restaurante. O cliente escolhe itens do cardápio, fecha o pedido e acompanha seu andamento. O gerente mantém o cardápio e atualiza os pedidos até a entrega.

Desenvolvi este projeto individualmente na disciplina de Programação Orientada a Objetos do IFPB, Campus Monteiro. Iniciei a implementação por conta própria e usei inteligência artificial como apoio nas etapas seguintes.

## Fluxo de um pedido

1. O cliente adiciona itens ao carrinho e envia o pedido.
2. Enquanto o pedido aguarda confirmação, o cliente pode cancelá-lo.
3. Após a confirmação, o gerente avança o pedido pelas etapas de preparo, saída para entrega e entrega.
4. O painel permite filtrar os pedidos por status. O total exibido soma os pedidos não cancelados, inclusive os que ainda estão em andamento.

## Como executar

Use o JDK 21, o Maven e um ambiente com interface gráfica. O Maven resolve as dependências do JavaFX 21.0.2 e do Gson 2.10.1 declaradas no `pom.xml`.

Na pasta que contém o `pom.xml`, execute:

```sh
mvn -version
mvn clean compile
mvn javafx:run
```

Confira se o primeiro comando indica Java 21. Na primeira abertura, configure o restaurante e o gerente. Use o cadastro na tela de login para criar um cliente.

**Use apenas dados fictícios e senhas de teste.** A aplicação grava arquivos JSON locais em `dados/`, incluindo senhas em texto puro. Mantenha essa pasta fora do Git. O projeto é uma demonstração acadêmica.

## Cardápio de exemplo

A pasta `exemplos-json/` contém um cardápio com 13 itens e as imagens correspondentes. Antes da importação, ajuste os campos `imagemPath` para as URIs locais das imagens no seu computador. No Windows, uma URI tem o formato `file:///C:/Projetos/FoodJava/exemplos-json/imagens/Cartola.png`.

Entre como gerente, abra a gestão do cardápio e importe o JSON ajustado uma única vez. A importação acrescenta itens à lista atual e pode gerar duplicatas. Para cadastrar uma foto manualmente, use uma imagem de 600 × 400 pixels.

## Organização do código

O pacote principal é `br.edu.ifpb.ads.foodjava`. A aplicação começa em `MainApp` e as telas são construídas em JavaFX.

| Pacote | Responsabilidade |
| --- | --- |
| `model` | Representa usuários, restaurante, itens e pedidos. A classe abstrata `Usuario` reúne os dados comuns a `Cliente` e `Gerente`. |
| `controller` | Coordena cadastro, autenticação, cardápio e pedidos. |
| `repository` | Lê e grava arquivos JSON com Gson. |
| `exceptions` | Representa violações de regras, como cancelamento fora do prazo. |
| `util` | Valida documentos de cadastro. |

## Roteiro de demonstração

Crie um pedido com dois itens e confira a soma. Cancele o pedido antes da confirmação e observe o histórico. Crie outro pedido, confirme como gerente e avance até a entrega. Compare os dois registros no painel do gerente.
