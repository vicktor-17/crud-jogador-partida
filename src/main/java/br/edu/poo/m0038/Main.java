package br.edu.poo.m0038;

import br.edu.poo.m0038.dao.JogadorDAO;
import br.edu.poo.m0038.dao.PartidaDAO;
import br.edu.poo.m0038.model.Jogador;
import br.edu.poo.m0038.model.Partida;
import br.edu.poo.m0038.service.ViaCepService;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final JogadorDAO jogadorDAO = new JogadorDAO();
    private static final PartidaDAO partidaDAO = new PartidaDAO();
    private static final ViaCepService viaCep = new ViaCepService();
    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private interface Acao {
        void executar() throws SQLException;
    }

    public static void main(String[] args) {
        int op;
        do {
            System.out.println("\n===== JOGOS DB =====");
            System.out.println("1 - Jogadores");
            System.out.println("2 - Partidas");
            System.out.println("0 - Sair");
            op = lerInt("Escolha: ");
            switch (op) {
                case 1:
                    menuJogadores();
                    break;
                case 2:
                    menuPartidas();
                    break;
                case 0:
                    System.out.println("Até logo!");
                    break;
                default:
                    System.out.println("Opção inválida.");
            }
        } while (op != 0);
    }

    // ===================== MENUS =====================

    private static void menuJogadores() {
        int op;
        do {
            System.out.println("\n--- JOGADORES ---");
            System.out.println("1 - Cadastrar");
            System.out.println("2 - Listar");
            System.out.println("3 - Buscar por ID");
            System.out.println("4 - Atualizar");
            System.out.println("5 - Remover");
            System.out.println("0 - Voltar");
            op = lerInt("Escolha: ");
            switch (op) {
                case 1:
                    executar(Main::cadastrarJogador);
                    break;
                case 2:
                    executar(Main::listarJogadores);
                    break;
                case 3:
                    executar(Main::buscarJogador);
                    break;
                case 4:
                    executar(Main::atualizarJogador);
                    break;
                case 5:
                    executar(Main::removerJogador);
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Opção inválida.");
            }
        } while (op != 0);
    }

    private static void menuPartidas() {
        int op;
        do {
            System.out.println("\n--- PARTIDAS ---");
            System.out.println("1 - Cadastrar");
            System.out.println("2 - Listar todas");
            System.out.println("3 - Listar por jogador");
            System.out.println("4 - Atualizar");
            System.out.println("5 - Remover");
            System.out.println("0 - Voltar");
            op = lerInt("Escolha: ");
            switch (op) {
                case 1:
                    executar(Main::cadastrarPartida);
                    break;
                case 2:
                    executar(Main::listarPartidas);
                    break;
                case 3:
                    executar(Main::listarPartidasPorJogador);
                    break;
                case 4:
                    executar(Main::atualizarPartida);
                    break;
                case 5:
                    executar(Main::removerPartida);
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Opção inválida.");
            }
        } while (op != 0);
    }

    // Centraliza o tratamento de erros para o programa nunca "cair"
    private static void executar(Acao acao) {
        try {
            acao.executar();
        } catch (IllegalArgumentException e) {
            System.out.println("Dados inválidos: " + e.getMessage());
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Operação não permitida pelo banco (e-mail já cadastrado ou registro inexistente).");
        } catch (SQLException e) {
            System.out.println("Erro de banco de dados: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Erro inesperado: " + e.getMessage());
        }
    }

    // ===================== JOGADORES =====================

    private static void cadastrarJogador() throws SQLException {
        String nome = lerLinha("Nome: ");
        String email = lerLinha("E-mail: ");
        String cep = lerLinha("CEP (8 números, sem traço): ");

        Jogador j = new Jogador(nome, email, cep);
        j.validar();

        if (!viaCep.preencherEndereco(j)) {
            System.out.println("O jogador será salvo sem endereço.");
        }

        jogadorDAO.inserir(j);
        System.out.println("Jogador cadastrado com ID " + j.getId() + ".");
    }

    private static void listarJogadores() throws SQLException {
        List<Jogador> lista = jogadorDAO.listar();
        if (lista.isEmpty()) {
            System.out.println("Nenhum jogador cadastrado.");
            return;
        }
        for (Jogador j : lista) {
            exibir(j);
        }
    }

    private static void buscarJogador() throws SQLException {
        int id = lerInt("ID do jogador: ");
        Jogador j = jogadorDAO.buscarPorId(id);
        if (j == null) {
            System.out.println("Jogador não encontrado.");
        } else {
            exibir(j);
        }
    }

    private static void atualizarJogador() throws SQLException {
        int id = lerInt("ID do jogador: ");
        Jogador j = jogadorDAO.buscarPorId(id);
        if (j == null) {
            System.out.println("Jogador não encontrado.");
            return;
        }
        exibir(j);
        System.out.println("(Pressione Enter para manter o valor atual)");

        String nome = lerLinha("Novo nome: ");
        String email = lerLinha("Novo e-mail: ");
        String cep = lerLinha("Novo CEP: ");

        if (!nome.isEmpty()) {
            j.setNome(nome);
        }
        if (!email.isEmpty()) {
            j.setEmail(email);
        }
        boolean cepMudou = !cep.isEmpty() && !cep.equals(j.getCep());
        if (cepMudou) {
            j.setCep(cep);
        }
        j.validar();

        if (cepMudou) {
            j.setLogradouro(null);
            j.setBairro(null);
            j.setCidade(null);
            j.setUf(null);
            if (!viaCep.preencherEndereco(j)) {
                System.out.println("O endereço ficará em branco.");
            }
        }

        if (jogadorDAO.atualizar(j)) {
            System.out.println("Jogador atualizado.");
        } else {
            System.out.println("Nada foi alterado.");
        }
    }

    private static void removerJogador() throws SQLException {
        int id = lerInt("ID do jogador: ");
        Jogador j = jogadorDAO.buscarPorId(id);
        if (j == null) {
            System.out.println("Jogador não encontrado.");
            return;
        }
        exibir(j);
        String confirma = lerLinha("Remover também apaga as partidas dele. Confirma? (S/N): ");
        if (!confirma.equalsIgnoreCase("S")) {
            System.out.println("Remoção cancelada.");
            return;
        }
        jogadorDAO.deletar(id);
        System.out.println("Jogador removido.");
    }

    private static void exibir(Jogador j) {
        System.out.printf("ID %d | %s | %s | CEP %s | %s, %s - %s/%s%n",
                j.getId(), j.getNome(), j.getEmail(), j.getCep(),
                Objects.toString(j.getLogradouro(), "-"),
                Objects.toString(j.getBairro(), "-"),
                Objects.toString(j.getCidade(), "-"),
                Objects.toString(j.getUf(), "-"));
    }

    // ===================== PARTIDAS =====================

    private static void cadastrarPartida() throws SQLException {
        int jogadorId = lerInt("ID do jogador: ");
        Jogador j = jogadorDAO.buscarPorId(jogadorId);
        if (j == null) {
            System.out.println("Jogador não encontrado. Cadastre o jogador primeiro.");
            return;
        }
        System.out.println("Jogador: " + j.getNome());

        String jogo = lerLinha("Nome do jogo: ");
        int pontuacao = lerInt("Pontuação: ");
        String resultado = lerResultado(false);
        LocalDate data = lerData("Data (dd/mm/aaaa): ");

        Partida p = new Partida(jogadorId, jogo, pontuacao, resultado, data);
        p.validar();
        partidaDAO.inserir(p);
        System.out.println("Partida cadastrada com ID " + p.getId() + ".");
    }

    private static void listarPartidas() throws SQLException {
        mostrarPartidas(partidaDAO.listar());
    }

    private static void listarPartidasPorJogador() throws SQLException {
        int jogadorId = lerInt("ID do jogador: ");
        if (jogadorDAO.buscarPorId(jogadorId) == null) {
            System.out.println("Jogador não encontrado.");
            return;
        }
        mostrarPartidas(partidaDAO.listarPorJogador(jogadorId));
    }

    private static void atualizarPartida() throws SQLException {
        int id = lerInt("ID da partida: ");
        Partida p = partidaDAO.buscarPorId(id);
        if (p == null) {
            System.out.println("Partida não encontrada.");
            return;
        }
        exibir(p);
        System.out.println("(Pressione Enter para manter o valor atual)");

        String jogo = lerLinha("Novo nome do jogo: ");
        if (!jogo.isEmpty()) {
            p.setJogo(jogo);
        }
        Integer pontuacao = lerIntOpcional("Nova pontuação: ");
        if (pontuacao != null) {
            p.setPontuacao(pontuacao);
        }
        String resultado = lerResultado(true);
        if (resultado != null) {
            p.setResultado(resultado);
        }
        LocalDate data = lerDataOpcional("Nova data (dd/mm/aaaa): ");
        if (data != null) {
            p.setDataPartida(data);
        }

        p.validar();
        if (partidaDAO.atualizar(p)) {
            System.out.println("Partida atualizada.");
        } else {
            System.out.println("Nada foi alterado.");
        }
    }

    private static void removerPartida() throws SQLException {
        int id = lerInt("ID da partida: ");
        Partida p = partidaDAO.buscarPorId(id);
        if (p == null) {
            System.out.println("Partida não encontrada.");
            return;
        }
        exibir(p);
        String confirma = lerLinha("Confirma a remoção? (S/N): ");
        if (!confirma.equalsIgnoreCase("S")) {
            System.out.println("Remoção cancelada.");
            return;
        }
        partidaDAO.deletar(id);
        System.out.println("Partida removida.");
    }

    private static void mostrarPartidas(List<Partida> lista) {
        if (lista.isEmpty()) {
            System.out.println("Nenhuma partida encontrada.");
            return;
        }
        for (Partida p : lista) {
            exibir(p);
        }
    }

    private static void exibir(Partida p) {
        System.out.printf("#%d | %s | %s | %d pts | %s | %s%n",
                p.getId(), p.getJogadorNome(), p.getJogo(), p.getPontuacao(),
                p.getResultado(), p.getDataPartida().format(FORMATO_DATA));
    }

    // ===================== LEITURA DE DADOS =====================

    private static String lerLinha(String mensagem) {
        System.out.print(mensagem);
        return sc.nextLine().trim();
    }

    private static int lerInt(String mensagem) {
        while (true) {
            String texto = lerLinha(mensagem);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    private static Integer lerIntOpcional(String mensagem) {
        while (true) {
            String texto = lerLinha(mensagem);
            if (texto.isEmpty()) {
                return null;
            }
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    private static LocalDate lerData(String mensagem) {
        while (true) {
            String texto = lerLinha(mensagem);
            try {
                return LocalDate.parse(texto, FORMATO_DATA);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Use o formato dd/mm/aaaa (ex: 25/12/2026).");
            }
        }
    }

    private static LocalDate lerDataOpcional(String mensagem) {
        while (true) {
            String texto = lerLinha(mensagem);
            if (texto.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(texto, FORMATO_DATA);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Use o formato dd/mm/aaaa (ex: 25/12/2026).");
            }
        }
    }

    private static String lerResultado(boolean opcional) {
        while (true) {
            String texto = lerLinha("Resultado (1-VITORIA, 2-DERROTA, 3-EMPATE"
                    + (opcional ? ", Enter mantém" : "") + "): ");
            if (texto.isEmpty() && opcional) {
                return null;
            }
            switch (texto) {
                case "1":
                    return "VITORIA";
                case "2":
                    return "DERROTA";
                case "3":
                    return "EMPATE";
                default:
                    System.out.println("Opção inválida.");
            }
        }
    }
}
