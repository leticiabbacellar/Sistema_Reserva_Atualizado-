package DAO;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Favorito;
import utils.Conexao;

public class FavoritoDAO {

    // ===================== CONSTANTES SQL =====================

    private static final String SELECT_BASE =
        "SELECT id_hospede, id_tipo_q, data_favoritado, checkin_favoritado, checkout_favoritado "
      + "FROM favorito";

    private static final String SQL_INSERT =
        "INSERT INTO favorito (id_hospede, id_tipo_q, checkin_favoritado, checkout_favoritado) "
      + "VALUES (?, ?, ?, ?)";

    private static final String SQL_UPDATE_DATAS =
        "UPDATE favorito SET checkin_favoritado = ?, checkout_favoritado = ? "
      + "WHERE id_hospede = ? AND id_tipo_q = ?";

    private static final String SQL_DELETE =
        "DELETE FROM favorito WHERE id_hospede = ? AND id_tipo_q = ?";

    private static final String SQL_EXISTE =
        "SELECT 1 FROM favorito WHERE id_hospede = ? AND id_tipo_q = ? LIMIT 1";

    private static final String SQL_BY_ID =
        SELECT_BASE + " WHERE id_hospede = ? AND id_tipo_q = ?";

    private static final String SQL_BY_HOSPEDE =
        SELECT_BASE + " WHERE id_hospede = ? ORDER BY data_favoritado DESC";

    // ===================== DEPENDÊNCIAS =====================

    private final HospedeDAO hospedeDAO = new HospedeDAO();
    private final Tipo_QuartoDAO tipoQuartoDAO = new Tipo_QuartoDAO();

    // ===================== CREATE =====================

    public void inserir(Favorito f) throws SQLException {
        validar(f);

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {

            ps.setInt(1, f.getHospede().getIdHospede());
            ps.setInt(2, f.getTipo_Quarto().getId_tipo_q());
            setDataOuNulo(ps, 3, f.getCheckin_favoritado());
            setDataOuNulo(ps, 4, f.getCheckout_favoritado());
            ps.executeUpdate();
        }
    }

    // ===================== READ =====================

    public List<Favorito> listar() throws SQLException {
        List<Favorito> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BASE);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(montarFavorito(rs));
            }
        }
        return lista;
    }

    public List<Favorito> listarPorHospede(int idHospede) throws SQLException {
        List<Favorito> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_BY_HOSPEDE)) {

            ps.setInt(1, idHospede);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarFavorito(rs));
                }
            }
        }
        return lista;
    }

    public Favorito buscarPorId(int idHospede, int idTipoQ) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_BY_ID)) {

            ps.setInt(1, idHospede);
            ps.setInt(2, idTipoQ);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarFavorito(rs);
                }
            }
        }
        return null;
    }

    public boolean existe(int idHospede, int idTipoQ) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_EXISTE)) {

            ps.setInt(1, idHospede);
            ps.setInt(2, idTipoQ);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ===================== UPDATE =====================

    public void atualizarDatas(Favorito f) throws SQLException {
        validar(f);

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_DATAS)) {

            setDataOuNulo(ps, 1, f.getCheckin_favoritado());
            setDataOuNulo(ps, 2, f.getCheckout_favoritado());
            ps.setInt(3, f.getHospede().getIdHospede());
            ps.setInt(4, f.getTipo_Quarto().getId_tipo_q());
            ps.executeUpdate();
        }
    }

    // ===================== DELETE =====================

    public void excluir(int idHospede, int idTipoQ) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {

            ps.setInt(1, idHospede);
            ps.setInt(2, idTipoQ);
            ps.executeUpdate();
        }
    }

    // ===================== MÉTODOS AUXILIARES =====================

    private Favorito montarFavorito(ResultSet rs) throws SQLException {
        Favorito f = new Favorito();
        f.setHospede(hospedeDAO.buscarPorId(rs.getInt("id_hospede")));
        f.setTipo_Quarto(tipoQuartoDAO.buscarPorId(rs.getInt("id_tipo_q")));

        Timestamp data = rs.getTimestamp("data_favoritado");
        if (data != null) {
            f.setData_favoritado(data.toLocalDateTime());
        }

        Date checkin = rs.getDate("checkin_favoritado");
        if (checkin != null) {
            f.setCheckin_favoritado(checkin.toLocalDate());
        }

        Date checkout = rs.getDate("checkout_favoritado");
        if (checkout != null) {
            f.setCheckout_favoritado(checkout.toLocalDate());
        }
        return f;
    }

    private void setDataOuNulo(PreparedStatement ps, int indice, LocalDate data) throws SQLException {
        if (data != null) {
            ps.setDate(indice, Date.valueOf(data));
        } else {
            ps.setNull(indice, Types.DATE);
        }
    }

    // ===================== VALIDAÇÕES =====================

    private void validar(Favorito f) {
        if (f == null) {
            throw new IllegalArgumentException("Favorito não pode ser nulo.");
        }
        if (f.getHospede() == null) {
            throw new IllegalArgumentException("O favorito precisa estar vinculado a um hóspede.");
        }
        if (f.getTipo_Quarto() == null) {
            throw new IllegalArgumentException("O favorito precisa estar vinculado a um tipo de quarto.");
        }
        LocalDate in = f.getCheckin_favoritado();
        LocalDate out = f.getCheckout_favoritado();
        if (in != null && out != null && !out.isAfter(in)) {
            throw new IllegalArgumentException("O check-out deve ser posterior ao check-in.");
        }
    }
}