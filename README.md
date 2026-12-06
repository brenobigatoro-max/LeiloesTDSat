# LeiloesTDSat

Sistema desktop em Java para uma casa de leilões, a partir do projeto inicial fornecido pelo SENAC.

## Status

Em desenvolvimento. As funcionalidades das Atividades 2 e 3 estão implementadas. O desenvolvimento de vendas utiliza a branch `melhorias`; a branch `main` recebe a versão integrada após os testes.

## Funcionalidades

- Tela inicial `cadastroVIEW` com cadastro de nome, valor e status inicial **A Venda** no MySQL.
- Mensagens de sucesso, erro de acesso ao banco e dados inválidos; limpeza dos campos após o cadastro.
- Listagem de todos os produtos, com ID, nome, valor e status.
- `ProdutosDAO.venderProduto(int id)`: atualiza o status para **Vendido** e informa se a alteração ocorreu.
- Tratamento de ID inválido, inexistente ou de produto já vendido.
- `ProdutosDAO.listarProdutosVendidos()`: consulta somente os produtos com status **Vendido**.
- Tela `vendasVIEW` com a tabela de produtos vendidos, atualização e retorno.
- Botão **Vender** funcional na listagem, com atualização do status exibido.
- Botão **Consultar Vendas** abre a tela de vendas.

## Tecnologias

Java, Swing, JDBC, MySQL, MySQL Connector/J 8.0.21, Apache NetBeans, Apache Ant, Git, Git Bash e GitHub.

## Preparar o banco

1. Inicie o MySQL e execute `sql/uc11.sql` no MySQL Workbench. O script cria `uc11`, a tabela `produtos` e os dados iniciais. IDs já existentes são preservados.
2. Copie `db.properties.example` para `db.properties`, na raiz do projeto.
3. Configure `user` e `password` para a sua conexão local. O modelo usa a porta 3306 e o fuso `America/Sao_Paulo`.

O arquivo local `db.properties` está no `.gitignore` e não acompanha o ZIP de entrega. A entrega contém apenas o modelo sem senha. As variáveis `LEILOES_DB_URL`, `LEILOES_DB_USER` e `LEILOES_DB_PASSWORD`, quando definidas, têm prioridade sobre o arquivo.

## Executar e utilizar

1. Abra a pasta `LeiloesTDSat` no NetBeans e selecione um JDK compatível com Java 18. Os testes foram executados com JDK 25.0.2 e `--release 18`.
2. Execute o projeto com **F6**. A classe principal é `cadastroVIEW`.
3. Cadastre um produto informando nome e valor inteiro em reais, sem centavos, por exemplo `1500`.
4. Clique em **Consultar Produtos** para visualizar os registros e seus IDs.
5. Digite o ID no campo de venda e clique em **Vender**. A mensagem confirma a venda e a tabela mostra o status **Vendido**.
6. Clique em **Consultar Vendas**. A nova tela mostra apenas os itens vendidos. **Atualizar** refaz a consulta; **Voltar** fecha essa tela e mantém a listagem.

## Testes de integração

A pasta `test` contém testes Java sem dependência de JUnit. Eles usam o banco local e os eventos dos componentes Swing da própria aplicação. Registros temporários são identificados por nomes únicos e removidos ao final; os produtos anteriores são preservados.

No Git Bash, a partir da raiz do projeto e com JDK compatível no PATH:

```bash
mkdir -p build/teste
javac --release 18 -encoding UTF-8 -d build/teste src/*.java test/*.java
java -cp 'build/teste;lib/mysql-connector-java-8.0.21.jar' SalvarProdutoTest
java -cp 'build/teste;lib/mysql-connector-java-8.0.21.jar' TelaCadastroTest sucesso
java -cp 'build/teste;lib/mysql-connector-java-8.0.21.jar' TelaCadastroTest validacao
java -cp 'build/teste;lib/mysql-connector-java-8.0.21.jar' ListagemTest
java -cp 'build/teste;lib/mysql-connector-java-8.0.21.jar' VenderProdutoTest
java -cp 'build/teste;lib/mysql-connector-java-8.0.21.jar' FiltroVendidosTest
java -cp 'build/teste;lib/mysql-connector-java-8.0.21.jar' TelaVendasTest
java -cp 'build/teste;lib/mysql-connector-java-8.0.21.jar' BotaoVenderTest
java -cp 'build/teste;lib/mysql-connector-java-8.0.21.jar' NavegacaoVendasTest
```

## Estrutura

- `src/`: classes Java e formulários NetBeans; `vendasVIEW.java` é uma tela Swing construída em código.
- `nbproject/` e `build.xml`: configurações NetBeans/Ant.
- `lib/`: bibliotecas JDBC; o classpath usa o Connector/J 8.0.21.
- `sql/uc11.sql`: estrutura e dados de teste.
- `test/`: testes de integração.
- `db.properties.example`: modelo da configuração local.

## Desenvolvedor e repositório

Breno Bigatoro, a partir do projeto inicial fornecido pelo SENAC.

https://github.com/brenobigatoro-max/LeiloesTDSat
