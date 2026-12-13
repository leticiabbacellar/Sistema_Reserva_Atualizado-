package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Tipo_Quarto;
import utils.Conexao;

public class Tipo_QuartoDAO {

    // ===================== CONSTANTES SQL =====================

    private static final String SELECT_BASE =
        "SELECT id_tipo_q, nome_tq, descricao, capacidade, preco_diaria FROM tipo_quarto";

    private static final String SQL_INSERT =
        "INSERT INTO tipo_quarto (nome_tq, descricao, capacidade, preco_diaria) VALUES (?, ?, ?, ?)";

    private static final String SQL_UPDATE =
        "UPDATE tipo_quarto SET nome_tq = ?, descricao = ?, capacidade = ?, preco_diaria = ? "
      + "WHERE id_tipo_q = ?";

    private static final String SQL_DELETE =
        "DELETE FROM tipo_quarto WHERE id_tipo_q = ?";

    private static final String SQL_BY_ID =
        SELECT_BASE + " WHERE id_tipo_q = ?";

    private static final String SQL_BY_CAPACIDADE =
        SELECT_BASE + " WHERE capacidade >= ? ORDER BY preco_diaria";

    // ===================== CREATE =====================

    public void inserir(Tipo_Quarto tq) throws SQLException {
        validar(tq);

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, tq.getNome_tq());
            ps.setString(2, tq.getDescricao());
            ps.setInt(3, tq.getCapacidade());
            ps.setFloat(4, tq.getPreco_diaria());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    tq.setId_tipo_q(rs.getInt(1));
                }
            }
        }
    }

    // ===================== READ =====================

    public List<Tipo_Quarto> listar() throws SQLException {
        List<Tipo_Quarto> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BASE);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(montarTipoQuarto(rs));
            }
        }
        return lista;
    }

    public Tipo_Quarto buscarPorId(int id) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_BY_ID)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarTipoQuarto(rs);
                }
            }
        }
        return null;
    }

    
    public List<Tipo_Quarto> listarPorCapacidade(int capacidadeMinima) throws SQLException {
        List<Tipo_Quarto> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_BY_CAPACIDADE)) {

            ps.setInt(1, capacidadeMinima);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarTipoQuarto(rs));
                }
            }
        }
        return lista;
    }

    // ===================== UPDATE =====================

    public void atualizar(Tipo_Quarto tq) throws SQLException {
        validar(tq);

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            ps.setString(1, tq.getNome_tq());
            ps.setString(2, tq.getDescricao());
            ps.setInt(3, tq.getCapacidade());
            ps.setFloat(4, tq.getPreco_diaria());
            ps.setInt(5, tq.getId_tipo_q());
            ps.executeUpdate();
        }
    }

    // ===================== DELETE =====================

    public void excluir(int idTipoQ) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {

            ps.setInt(1, idTipoQ);
            ps.executeUpdate();
        }
    }

    // ===================== MÉTODOS AUXILIARES =====================

    private Tipo_Quarto montarTipoQuarto(ResultSet rs) throws SQLException {
        Tipo_Quarto tq = new Tipo_Quarto();
        tq.setId_tipo_q(rs.getInt("id_tipo_q"));
        tq.setNome_tq(rs.getString("nome_tq"));
        tq.setDescricao(rs.getString("descricao"));
        tq.setCapacidade(rs.getInt("capacidade"));
        tq.setPreco_diaria(rs.getFloat("preco_diaria"));
        return tq;
    }

    // ===================== VALIDAÇÕES =====================


    private void validar(Tipo_Quarto tq) {
        if (tq == null) {
            throw new IllegalArgumentException("Tipo de quarto não pode ser nulo.");
        }
        if (tq.getNome_tq() == null || tq.getNome_tq().isBlank() || tq.getNome_tq().length() > 50) {
            throw new IllegalArgumentException("O nome é obrigatório e deve ter até 50 caracteres.");
        }
        if (tq.getCapacidade() <= 0) {
            throw new IllegalArgumentException("A capacidade deve ser maior que zero.");
        }
        if (tq.getPreco_diaria() <= 0) {
            throw new IllegalArgumentException("O preço da diária deve ser maior que zero.");
        }
    }
}