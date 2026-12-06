# LeiloesTDSat

Sistema desktop em Java para apoiar as rotinas de uma casa de leilões, com foco no cadastro e na consulta de produtos, incluindo nome, valor e situação de venda.

## Status do projeto

Em desenvolvimento. Esta versão corresponde ao projeto inicial disponibilizado para a Atividade 1 da UC11 do SENAC, organizado em um repositório Git e publicado no GitHub.

## Tecnologias utilizadas

- Java e Swing para a aplicação desktop e suas telas.
- MySQL para o banco de dados.
- JDBC e MySQL Connector/J para a conexão com o banco.
- Apache NetBeans e Apache Ant para a organização e a compilação do projeto.
- Git, Git Bash e GitHub para o versionamento e o compartilhamento do código.

## Estrutura do projeto

- `src/`: classes Java e formulários de cadastro e listagem de produtos.
- `nbproject/`: configurações do projeto NetBeans.
- `lib/`: bibliotecas JDBC fornecidas no projeto inicial.
- `sql/uc11.sql`: script do banco de dados e seus dados iniciais de teste.
- `build.xml`: configuração de compilação com Ant.

## Banco de dados

O banco utilizado é `uc11`, com a tabela `produtos`. Antes de executar o script `sql/uc11.sql`, crie ou selecione o banco `uc11` no MySQL Workbench. O script inclui os produtos PS4, Xbox 360, Iphone 12 e PS2 como dados iniciais.

## Abrir no NetBeans

1. Instale um JDK compatível com a configuração Java 18 do projeto inicial.
2. No NetBeans, selecione **Arquivo > Abrir Projeto** e escolha a pasta `LeiloesTDSat`.
3. Para abrir a tela inicial, execute a classe `cadastroVIEW`.

## Responsável pelo versionamento

Breno Bigatoro, a partir do projeto inicial fornecido pelo SENAC.

## Repositório

https://github.com/brenobigatoro-max/LeiloesTDSat
