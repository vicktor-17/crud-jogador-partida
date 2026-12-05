# Jogos DB - CRUD de Jogadores e Partidas

Aplicação Java de console (menu com `Scanner`) com CRUD completo de duas entidades
relacionadas, banco MySQL via JDBC e consumo da API pública ViaCEP.

## Entidades

- **Jogador** (`id`, `nome`, `email`, `cep`, `logradouro`, `bairro`, `cidade`, `uf`)
- **Partida** (`id`, `jogador_id`, `jogo`, `pontuacao`, `resultado`, `data_partida`)

Relacionamento: um jogador possui várias partidas (`partida.jogador_id` -> `jogador.id`,
com `ON DELETE CASCADE`).

## Funcionalidades

- Cadastrar, listar, buscar, atualizar e remover jogadores
- Cadastrar, listar (todas ou por jogador), atualizar e remover partidas
- Validações: nome, e-mail, CEP com 8 números, pontuação não negativa, resultado
  (VITORIA, DERROTA ou EMPATE), data válida e não futura
- Tratamento de erros de digitação e de banco (e-mail duplicado, jogador inexistente etc.)
- **API externa (ViaCEP):** ao cadastrar ou atualizar o CEP de um jogador, o endereço
  (logradouro, bairro, cidade e UF) é buscado automaticamente

## Dependências

- JDK 17 ou superior
- Maven 3.8+
- MySQL 8+ em execução na porta 3306
- Acesso à internet (para consultar o ViaCEP)

Bibliotecas Maven (já declaradas no `pom.xml`): `mysql-connector-j`, `dotenv-java` e `gson`.

## Como rodar

1. Clone o repositório e entre na pasta do projeto.

2. Crie o banco e as tabelas executando o script no MySQL:

   ```bash
   mysql -u root -p < schema.sql
   ```

3. Crie o arquivo `.env` a partir do exemplo:

   ```bash
   cp .env.example .env
   ```

   Abra o `.env` e ajuste usuário e senha do seu MySQL:

   ```
   DB_URL=jdbc:mysql://localhost:3306/jogos_db
   DB_USER=root
   DB_PASSWORD=root
   VIACEP_URL=https://viacep.com.br/ws
   ```

4. Compile e execute na raiz do projeto (onde está o `pom.xml` e o `.env`):

   ```bash
   mvn compile exec:java
   ```

## Estrutura

```
src/main/java/br/edu/poo/m0038/
  Main.java                 menu interativo
  config/ConexaoBD.java     conexão JDBC (lê o .env)
  model/Jogador.java        entidade + validações
  model/Partida.java        entidade + validações
  dao/JogadorDAO.java       CRUD de jogadores
  dao/PartidaDAO.java       CRUD de partidas
  service/ViaCepService.java consumo da API ViaCEP
schema.sql                  criação do banco e tabelas
.env.example                modelo das variáveis de ambiente
```

## Problemas comuns

- **`DotenvException` / arquivo .env não encontrado:** execute o comando na raiz do projeto
  e confirme que o `.env` existe.
- **`Access denied for user`:** confira `DB_USER` e `DB_PASSWORD` no `.env`.
- **`Unknown database 'jogos_db'`:** rode o `schema.sql` (passo 2).
- **`ERROR 1698 Access denied for user 'root'` (Linux):** o root do MySQL usa autenticação do sistema;
  rode `sudo mysql < schema.sql` ou crie um usuário próprio e coloque no `.env`.
