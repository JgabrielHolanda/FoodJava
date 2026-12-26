# FoodJava

Aplicação desktop para gerenciar pedidos de um restaurante. O cliente escolhe itens do cardápio, fecha o pedido e acompanha seu andamento. O gerente mantém o cardápio e atualiza os pedidos até a entrega.

Desenvolvi este projeto individualmente na disciplina de Programação Orientada a Objetos do IFPB, Campus Monteiro. Iniciei a implementação por conta própria e usei inteligência artificial como apoio nas etapas seguintes.

## FoodJava em funcionamento

| Cardápio do cliente | Painel do gerente |
| :--- | :--- |
| [![Cardápio com fotos, preços e botão para adicionar ao pedido](docs/imagens/cardapio.webp)](docs/imagens/cardapio.webp) | [![Painel com um pedido cancelado e outro entregue](docs/imagens/painel.webp)](docs/imagens/painel.webp) |
| O cliente escolhe os itens e acompanha a quantidade no carrinho. | O gerente filtra pedidos e atualiza o andamento de cada entrega. |

<details>
<summary>Ver login, histórico do cliente e gestão do cardápio</summary>

### Acesso ao sistema

![Tela de entrada com acesso ao cadastro de clientes](docs/imagens/login.webp)

### Histórico do cliente

O cliente pode consultar os itens do pedido e solicitar o cancelamento enquanto aguarda a confirmação.

![Pedido com três itens no valor de R$ 24,90 aguardando confirmação](docs/imagens/historico.webp)

### Gestão do cardápio

O gerente pode cadastrar pratos com foto, remover itens e importar uma lista em JSON.

![Lista de produtos cadastrados, preços e opções de gerenciamento](docs/imagens/gestao.webp)

</details>

## Fluxo de um pedido

```mermaid
flowchart TD
    A[Aguardando confirmação] --> B[Confirmado]
    A --> C[Cancelado]
    B --> D[Em preparo]
    D --> E[Saiu para entrega]
    E --> F[Entregue]
```

No teste de persistência, o painel manteve os dois pedidos após reiniciar a aplicação. O pedido cancelado de R$ 24,90 ficou fora da soma. O entregue de R$ 67,30 correspondeu ao total exibido. O painel também inclui pedidos em andamento no cálculo, por isso o total pode diferir do valor das entregas concluídas.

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

A pasta `exemplos-json/` contém um cardápio com 13 itens e as imagens correspondentes. Os caminhos das fotos são relativos à raiz do projeto, por isso execute a aplicação na pasta que contém o `pom.xml`.

Entre como gerente, abra a gestão do cardápio e importe `cardapio_exemplo.json` uma única vez. A importação acrescenta itens à lista atual e pode gerar duplicatas. Para cadastrar uma foto manualmente, use uma imagem de 600 × 400 pixels.

## Testes

```sh
mvn test
```

Os testes verificam o total e as etapas do pedido, o cancelamento, os preços, a validação de CPF e CNPJ, os cadastros recusados e as fotos do cardápio de exemplo. Eles não gravam dados na pasta `dados/`.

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
