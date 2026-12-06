# LeiloesTDSat

Sistema desktop em Java para uma casa de leilões, desenvolvido a partir do projeto inicial fornecido pelo SENAC.

## Status

Em desenvolvimento. As funcionalidades solicitadas na Atividade 2 foram implementadas e testadas com MySQL.

## Funcionalidades da Atividade 2

- Abertura do projeto pela tela `cadastroVIEW`.
- Cadastro de produtos no MySQL pelo botão **Cadastrar**, com nome, valor e status inicial **A Venda**.
- Mensagens de sucesso, falha na conexão e dados inválidos.
- Limpeza dos campos após um cadastro bem-sucedido.
- Consulta de todos os produtos na tela **Consultar Produtos**, com ID, nome, valor e status.
- Atualização da listagem sem duplicar linhas e retorno à tela de cadastro.

## Tecnologias

Java, Swing, JDBC, MySQL, MySQL Connector/J 8.0.21, Apache NetBeans, Apache Ant, Git, Git Bash e GitHub.

## Preparar o banco

1. Inicie o serviço MySQL.
2. Abra `sql/uc11.sql` no MySQL Workbench e execute o script completo. Ele cria o banco `uc11`, a tabela `produtos` e inclui os dados de teste. Registros com IDs já existentes são preservados.
3. Copie `db.properties.example` para `db.properties`, na raiz do projeto.
4. Ajuste `user` e `password` com os dados da sua conexão. O endereço padrão aponta para o MySQL local, porta 3306, banco `uc11`, com o fuso `America/Sao_Paulo`.

O arquivo `db.properties` é local e está no `.gitignore`. A cópia para entrega contém apenas o modelo `db.properties.example`, sem a senha de acesso.

As variáveis de ambiente `LEILOES_DB_URL`, `LEILOES_DB_USER` e `LEILOES_DB_PASSWORD`, quando definidas, têm prioridade sobre o arquivo local.

## Executar no NetBeans

1. Use um JDK 18 ou superior com suporte ao nível de compilação Java 18. Os testes desta entrega utilizaram o JDK 25.0.2.
2. Abra a pasta `LeiloesTDSat` em **Arquivo > Abrir Projeto**.
3. Selecione um JDK compatível nas propriedades do projeto, caso necessário.
4. Execute o projeto com **F6**. A classe principal já está configurada como `cadastroVIEW`.

O campo Valor mantém o tipo inteiro do banco original: informe valores em reais sem centavos, por exemplo `1500`. Nome vazio, valor vazio, texto, zero, números negativos e números fora do limite do tipo inteiro são tratados com mensagens.

## Testes de integração

A pasta `test` contém testes executáveis com o próprio Java, sem dependência de JUnit. Eles verificam persistência real, mensagens e navegação Swing, entradas inválidas e a tabela de produtos. Os registros temporários criados pelos testes são removidos ao final.

Com o banco configurado, execute os comandos abaixo no Git Bash a partir da raiz do projeto, usando um JDK compatível no PATH:

```bash
mkdir -p build/teste
javac --release 18 -encoding UTF-8 -d build/teste src/*.java test/*.java
java -cp 'build/teste;lib/mysql-connector-java-8.0.21.jar' SalvarProdutoTest
java -cp 'build/teste;lib/mysql-connector-java-8.0.21.jar' TelaCadastroTest sucesso
java -cp 'build/teste;lib/mysql-connector-java-8.0.21.jar' TelaCadastroTest validacao
java -cp 'build/teste;lib/mysql-connector-java-8.0.21.jar' ListagemTest
```

## Estrutura

- `src/`: classes Java e formulários NetBeans.
- `nbproject/` e `build.xml`: configuração do projeto NetBeans/Ant.
- `lib/`: bibliotecas fornecidas no projeto; o classpath usa o Connector/J 8.0.21.
- `sql/uc11.sql`: estrutura e dados de teste.
- `test/`: testes de integração.
- `db.properties.example`: modelo de configuração local.

## Desenvolvedor

Breno Bigatoro, a partir do projeto inicial fornecido pelo SENAC.

## Repositório

https://github.com/brenobigatoro-max/LeiloesTDSat
