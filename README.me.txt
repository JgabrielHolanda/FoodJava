# 🍔 FoodJava - Sistema de Gestão de Restaurante

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=java&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-Java_GUI-blue?style=for-the-badge)
![GSON](https://img.shields.io/badge/GSON-JSON_Parser-green?style=for-the-badge)

Projeto final desenvolvido para a disciplina de Programação Orientada a Objetos (POO). O **FoodJava** é um sistema completo de e-commerce e gestão para restaurantes, separando a experiência do **Cliente** (que realiza pedidos) da do **Gerente** (que controla o cardápio e acompanha o financeiro).

## 🚀 Principais Funcionalidades

### 👨‍🍳 Módulo do Gerente
* **Configuração Inicial:** O sistema deteta a primeira execução e exige a configuração dos dados do Restaurante e do Gerente.
* **Painel Financeiro Ao Vivo:** Cálculo de faturamento válido e filtro de pedidos por status (Em Preparo, Saiu para Entrega, Cancelado, etc).
* **Gestão de Cardápio (CRUD):** Adição e remoção de pratos com **validação rígida de imagens** (apenas aceita proporção exata de 600x400 pixels para manter o design limpo).
* **Importação Inteligente:** Importação de cardápios via ficheiro `.json` diretamente pelo Windows Explorer.

### 🛒 Módulo do Cliente
* **Vitrine Dinâmica:** Visualização de pratos com imagens carregadas localmente e layout responsivo.
* **Carrinho de Compras:** Adição de itens e cálculo automático do valor total do pedido.
* **Histórico e Cancelamento:** O cliente pode consultar recibos detalhados dos seus pedidos e cancelar compras (desde que o gerente ainda não tenha começado a preparar).

## 🧠 Arquitetura e Requisitos Técnicos Aplicados

Este projeto foi construído seguindo rigorosos padrões de Engenharia de Software:

1. **Padrão MVC:** Separação clara entre `model`, `view` (JavaFX) e `controller`.
2. **Orientação a Objetos (Polimorfismo e Herança):** Classe abstrata `Usuario` implementada pelas entidades `Cliente` e `Gerente`, permitindo logins dinâmicos.
3. **Persistência de Dados (JSON):** Uso da biblioteca externa **Google GSON** para leitura e escrita nativa de `Listas` de objetos.
4. **Tratamento de Exceções Personalizadas:** Criação de mais de 6 exceções de regras de negócio (ex: `CarrinhoVazioException`, `ItemVinculadoException`, `DocumentoInvalidoException`), garantindo que o programa nunca sofra *crashes* inesperados.
5. **Validação Estrutural:** Algoritmo matemático real para validação de CPFs e CNPJs.

## ⚙️ Como Executar o Projeto

1. Certifique-se de ter o **JDK** e o **JavaFX** configurados na sua máquina ou IDE (Eclipse/IntelliJ).
2. Adicione a biblioteca **GSON** ao seu *Build Path* ou *pom.xml* (Maven).
3. Faça o clone deste repositório:
   ```bash
   git clone [https://github.com/SEU-USUARIO/FoodJava.git](https://github.com/SEU-USUARIO/FoodJava.git)