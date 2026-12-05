package br.edu.poo.m0038.dao;

import br.edu.poo.m0038.config.ConexaoBD;
import br.edu.poo.m0038.model.Jogador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JogadorDAO {

    public void inserir(Jogador j) throws SQLException {
        String sql = "INSERT INTO jogador (nome, email, cep, logradouro, bairro, cidade, uf) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, j);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    j.setId(rs.getInt(1));
                }
            }
        }
    }

    public List<Jogador> listar() throws SQLException {
        String sql = "SELECT * FROM jogador ORDER BY id";
        List<Jogador> lista = new ArrayList<>();
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public Jogador buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM jogador WHERE id = ?";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public boolean atualizar(Jogador j) throws SQLException {
        String sql = "UPDATE jogador SET nome = ?, email = ?, cep = ?, logradouro = ?, "
                + "bairro = ?, cidade = ?, uf = ? WHERE id = ?";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, j);
            ps.setInt(8, j.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deletar(int id) throws SQLException {
        String sql = "DELETE FROM jogador WHERE id = ?";
        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private void preencher(PreparedStatement ps, Jogador j) throws SQLException {
        ps.setString(1, j.getNome().trim());
        ps.setString(2, j.getEmail().trim());
        ps.setString(3, j.getCep());
        ps.setString(4, j.getLogradouro());
        ps.setString(5, j.getBairro());
        ps.setString(6, j.getCidade());
        ps.setString(7, j.getUf());
    }

    private Jogador mapear(ResultSet rs) throws SQLException {
        Jogador j = new Jogador();
        j.setId(rs.getInt("id"));
        j.setNome(rs.getString("nome"));
        j.setEmail(rs.getString("email"));
        j.setCep(rs.getString("cep"));
        j.setLogradouro(rs.getString("logradouro"));
        j.setBairro(rs.getString("bairro"));
        j.setCidade(rs.getString("cidade"));
        j.setUf(rs.getString("uf"));
        return j;
    }
}
