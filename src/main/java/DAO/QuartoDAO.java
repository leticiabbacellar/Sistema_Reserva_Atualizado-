package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Quarto;
import model.Tipo_Quarto;
import utils.Conexao;
import utils.StatusQuarto;

public class QuartoDAO {

    // ===================== CONSTANTES SQL =====================

    private static final String SELECT_BASE =
        "SELECT q.id_quarto, q.numero, q.andar, q.status, "
      + "t.id_tipo_q, t.nome_tq, t.descricao, t.capacidade, t.preco_diaria "
      + "FROM quarto q "
      + "JOIN tipo_quarto t ON q.id_tipo_q = t.id_tipo_q";

    private static final String SQL_INSERT =
        "INSERT INTO quarto (numero, andar, status, id_tipo_q) VALUES (?, ?, ?, ?)";

    private static final String SQL_UPDATE =
        "UPDATE quarto SET numero = ?, andar = ?, status = ?, id_tipo_q = ? WHERE id_quarto = ?";

    private static final String SQL_UPDATE_STATUS =
        "UPDATE quarto SET status = ? WHERE id_quarto = ?";

    private static final String SQL_DELETE =
        "DELETE FROM quarto WHERE id_quarto = ?";

    private static final String SQL_BY_ID =
        SELECT_BASE + " WHERE q.id_quarto = ?";

    private static final String SQL_BY_NUMERO =
        SELECT_BASE + " WHERE q.numero = ?";

    private static final String SQL_BY_STATUS =
        SELECT_BASE + " WHERE q.status = ? ORDER BY q.numero";

    private static final String SQL_BY_TIPO =
        SELECT_BASE + " WHERE q.id_tipo_q = ? ORDER BY q.numero";

    private static final String SQL_EXISTE_NUMERO =
        "SELECT 1 FROM quarto WHERE numero = ? LIMIT 1";

    // ===================== CREATE =====================

    public void inserir(Quarto q) throws SQLException {
        validar(q);

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, q.getNumero());
            ps.setInt(2, q.getAndar());
            ps.setString(3, statusParaBanco(q.getStatus()));
            ps.setInt(4, q.getTipo_Quarto().getId_tipo_q());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    q.setId_quarto(rs.getInt(1));
                }
            }
        }
    }

    // ===================== READ =====================

    public List<Quarto> listar() throws SQLException {
        List<Quarto> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BASE);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(montarQuarto(rs));
            }
        }
        return lista;
    }

    public Quarto buscarPorId(int id) throws SQLException {
        return buscarUnico(SQL_BY_ID, id);
    }

    public Quarto buscarPorNumero(int numero) throws SQLException {
        // numero é UNIQUE: no máximo um quarto por número
        return buscarUnico(SQL_BY_NUMERO, numero);
    }

    public List<Quarto> listarPorStatus(StatusQuarto status) throws SQLException {
        List<Quarto> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_BY_STATUS)) {

            ps.setString(1, statusParaBanco(status));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarQuarto(rs));
                }
            }
        }
        return lista;
    }

    public List<Quarto> listarPorTipo(int idTipoQ) throws SQLException {
        List<Quarto> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_BY_TIPO)) {

            ps.setInt(1, idTipoQ);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarQuarto(rs));
                }
            }
        }
        return lista;
    }

    public boolean existePorNumero(int numero) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_EXISTE_NUMERO)) {

            ps.setInt(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ===================== UPDATE =====================

    public void atualizar(Quarto q) throws SQLException {
        validar(q);

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            ps.setInt(1, q.getNumero());
            ps.setInt(2, q.getAndar());
            ps.setString(3, statusParaBanco(q.getStatus()));
            ps.setInt(4, q.getTipo_Quarto().getId_tipo_q());
            ps.setInt(5, q.getId_quarto());
            ps.executeUpdate();
        }
    }

    // Atalho para check-in/check-out/manutenção, sem precisar montar o Quarto inteiro
    public void atualizarStatus(int idQuarto, StatusQuarto status) throws SQLException {
        if (status == null) {
            throw new IllegalArgumentException("O status é obrigatório.");
        }

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_STATUS)) {

            ps.setString(1, statusParaBanco(status));
            ps.setInt(2, idQuarto);
            ps.executeUpdate();
        }
    }

    // ===================== DELETE =====================

    public void excluir(int id) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ===================== MÉTODOS AUXILIARES =====================

    private Quarto buscarUnico(String sql, int parametro) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarQuarto(rs);
                }
            }
        }
        return null;
    }

    private Quarto montarQuarto(ResultSet rs) throws SQLException {
        Tipo_Quarto t = new Tipo_Quarto();
        t.setId_tipo_q(rs.getInt("id_tipo_q"));
        t.setNome_tq(rs.getString("nome_tq"));
        t.setDescricao(rs.getString("descricao"));
        t.setCapacidade(rs.getInt("capacidade"));
        t.setPreco_diaria(rs.getFloat("preco_diaria"));

        Quarto q = new Quarto();
        q.setId_quarto(rs.getInt("id_quarto"));
        q.setNumero(rs.getInt("numero"));
        q.setAndar(rs.getInt("andar"));
        q.setStatus(statusDoBanco(rs.getString("status")));
        q.setTipo_Quarto(t);
        return q;
    }

    private String statusParaBanco(StatusQuarto status) {
        return status.name().toLowerCase();
    }

    private StatusQuarto statusDoBanco(String valor) {
        return StatusQuarto.valueOf(valor.toUpperCase());
    }

    // ===================== VALIDAÇÕES =====================

    private void validar(Quarto q) {
        if (q == null) {
            throw new IllegalArgumentException("Quarto não pode ser nulo.");
        }
        if (q.getNumero() <= 0) {
            throw new IllegalArgumentException("O número do quarto deve ser maior que zero.");
        }
        if (q.getAndar() < 0) {
            throw new IllegalArgumentException("O andar não pode ser negativo.");
        }
        if (q.getStatus() == null) {
            throw new IllegalArgumentException("O status é obrigatório.");
        }
        if (q.getTipo_Quarto() == null) {
            throw new IllegalArgumentException("O quarto precisa estar vinculado a um tipo de quarto.");
        }
    }
}