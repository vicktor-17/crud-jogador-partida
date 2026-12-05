package br.edu.poo.m0038.dao;

import br.edu.poo.m0038.config.ConexaoBD;
import br.edu.poo.m0038.model.Partida;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PartidaDAO {

    private static final String SELECT_BASE =
            "SELECT p.id, p.jogador_id, j.nome AS jogador_nome, p.jogo, p.pontuacao, "
            + "p.resultado, p.data_partida "
            + "FROM partida p JOIN jogador j ON j.id = p.jogador_id ";

    public void inserir(Partida p) throws SQLException {
        String sql = "INSERT INTO partida (jogador_id, jogo, pontuacao, resultado, data_partida) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getJogadorId());
            ps.setString(2, p.getJogo().trim());
            ps.setInt(3, p.getPontuacao());
            ps.setString(4, p.getResultado());
            ps.setDate(5, Date.valueOf(p.getDataPartida()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setId(rs.getInt(1));
                }
            }
        }
    }

    public List<Partida> listar() throws SQLException {
        return consultar(SELECT_BASE + "ORDER BY p.data_partida DESC, p.id DESC", null);
    }

    public List<Partida> listarPorJogador(int jogadorId) throws SQLException {
        return consultar(SELECT_BASE + "WHERE p.jogador_id = ? ORDER BY p.data_partida DESC, p.id DESC",
                jogadorId);
    }

    public Partida buscarPorId(int id) throws SQLException {
        List<Partida> lista = consultar(SELECT_BASE + "WHERE p.id = ?", id);
        return lista.isEmpty() ? null : lista.get(0);
    }

    public boolean atualizar(Partida p) throws SQLException {
        String sql = "UPDATE partida SET jogo = ?, pontuacao = ?, resultado = ?, data_partida = ? "
                + "WHERE id = ?";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getJogo().trim());
            ps.setInt(2, p.getPontuacao());
            ps.setString(3, p.getResultado());
            ps.setDate(4, Date.valueOf(p.getDataPartida()));
            ps.setInt(5, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deletar(int id) throws SQLException {
        String sql = "DELETE FROM partida WHERE id = ?";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private List<Partida> consultar(String sql, Integer parametro) throws SQLException {
        List<Partida> lista = new ArrayList<>();
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (parametro != null) {
                ps.setInt(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Partida p = new Partida();
                    p.setId(rs.getInt("id"));
                    p.setJogadorId(rs.getInt("jogador_id"));
                    p.setJogadorNome(rs.getString("jogador_nome"));
                    p.setJogo(rs.getString("jogo"));
                    p.setPontuacao(rs.getInt("pontuacao"));
                    p.setResultado(rs.getString("resultado"));
                    p.setDataPartida(rs.getDate("data_partida").toLocalDate());
                    lista.add(p);
                }
            }
        }
        return lista;
    }
}
