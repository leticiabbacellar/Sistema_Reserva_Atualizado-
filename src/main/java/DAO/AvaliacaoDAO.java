package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import model.Avaliacao;
import utils.Conexao;

public class AvaliacaoDAO {

    // ===================== CONSTANTES SQL =====================

    private static final String SELECT_BASE =
        "SELECT id_avaliacao, id_reserva, nota, comentario, data_avaliacao FROM avaliacao";

    private static final String SQL_INSERT =
        "INSERT INTO avaliacao (id_reserva, nota, comentario) VALUES (?, ?, ?)";

    private static final String SQL_UPDATE =
        "UPDATE avaliacao SET nota = ?, comentario = ? WHERE id_avaliacao = ?";

    private static final String SQL_DELETE =
        "DELETE FROM avaliacao WHERE id_avaliacao = ?";

    private static final String SQL_BY_ID =
        SELECT_BASE + " WHERE id_avaliacao = ?";

    private static final String SQL_BY_RESERVA =
        SELECT_BASE + " WHERE id_reserva = ?";

    // ===================== DEPENDÊNCIAS =====================

    private final ReservaDAO reservaDAO = new ReservaDAO();

    // ===================== CREATE =====================

    public void inserir(Avaliacao a) throws SQLException {
        validar(a);

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, a.getReserva().getId_reserva());
            ps.setInt(2, a.getNota());
            ps.setString(3, a.getComentario());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    a.setId_avaliacao(rs.getInt(1));
                }
            }
        }
    }

    // ===================== READ =====================

    public List<Avaliacao> listar() throws SQLException {
        List<Avaliacao> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BASE);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(montarAvaliacao(rs));
            }
        }
        return lista;
    }

    public Avaliacao buscarPorId(int id) throws SQLException {
        return buscarUnico(SQL_BY_ID, id);
    }

    public Avaliacao buscarPorReserva(int idReserva) throws SQLException {
        // id_reserva é UNIQUE: no máximo uma avaliação por reserva
        return buscarUnico(SQL_BY_RESERVA, idReserva);
    }

    public boolean existePorReserva(int idReserva) throws SQLException {
        String sql = "SELECT 1 FROM avaliacao WHERE id_reserva = ? LIMIT 1";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idReserva);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ===================== UPDATE =====================

    public void atualizar(Avaliacao a) throws SQLException {
        validarNota(a.getNota());

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            ps.setInt(1, a.getNota());
            ps.setString(2, a.getComentario());
            ps.setInt(3, a.getId_avaliacao());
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

    private Avaliacao buscarUnico(String sql, int parametro) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarAvaliacao(rs);
                }
            }
        }
        return null;
    }

    private Avaliacao montarAvaliacao(ResultSet rs) throws SQLException {
        Avaliacao a = new Avaliacao();
        a.setId_avaliacao(rs.getInt("id_avaliacao"));
        a.setReserva(reservaDAO.buscarPorId(rs.getInt("id_reserva")));
        a.setNota(rs.getInt("nota"));
        a.setComentario(rs.getString("comentario"));

        Timestamp data = rs.getTimestamp("data_avaliacao");
        if (data != null) {
            a.setData_avaliacao(data.toLocalDateTime());
        }
        return a;
    }

    // ===================== VALIDAÇÕES =====================

    private void validar(Avaliacao a) {
        if (a == null) {
            throw new IllegalArgumentException("Avaliação não pode ser nula.");
        }
        if (a.getReserva() == null) {
            throw new IllegalArgumentException("A avaliação precisa estar vinculada a uma reserva.");
        }
        validarNota(a.getNota());
    }

    // Espelha o CHECK (nota BETWEEN 1 AND 5) da tabela
    private void validarNota(int nota) {
        if (nota < 1 || nota > 5) {
            throw new IllegalArgumentException("A nota deve estar entre 1 e 5.");
        }
    }
}