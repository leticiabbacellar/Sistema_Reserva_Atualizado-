package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import model.Quarto;
import model.Reserva;
import model.ReservaQuartos;
import utils.Conexao;
import utils.StatusReserva;

public class ReservaQuartosDAO {

    // ===================== CONSTANTES SQL =====================

    private static final String SELECT_BASE =
        "SELECT id_quarto, id_reserva, preco_diaria, num_hospede, valor_desconto, "
      + "obs_hospedes, data_checkin, data_checkout, status "
      + "FROM reserva_quartos";

    private static final String SQL_INSERT =
        "INSERT INTO reserva_quartos (id_quarto, id_reserva, preco_diaria, num_hospede, "
      + "valor_desconto, obs_hospedes, data_checkin, data_checkout, status) "
      + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
        "UPDATE reserva_quartos SET preco_diaria = ?, num_hospede = ?, valor_desconto = ?, "
      + "obs_hospedes = ?, data_checkin = ?, data_checkout = ?, status = ? "
      + "WHERE id_reserva = ? AND id_quarto = ?";

    private static final String SQL_UPDATE_STATUS =
        "UPDATE reserva_quartos SET status = ? WHERE id_reserva = ? AND id_quarto = ?";

    private static final String SQL_DELETE =
        "DELETE FROM reserva_quartos WHERE id_reserva = ? AND id_quarto = ?";

    private static final String SQL_DELETE_POR_RESERVA =
        "DELETE FROM reserva_quartos WHERE id_reserva = ?";

    private static final String SQL_BY_ID =
        SELECT_BASE + " WHERE id_reserva = ? AND id_quarto = ?";

    private static final String SQL_BY_RESERVA =
        SELECT_BASE + " WHERE id_reserva = ? ORDER BY data_checkin";

    private static final String SQL_BY_QUARTO =
        SELECT_BASE + " WHERE id_quarto = ? ORDER BY data_checkin DESC";

    private static final String SQL_EXISTE =
        "SELECT 1 FROM reserva_quartos WHERE id_reserva = ? AND id_quarto = ? LIMIT 1";

    // Conflito de datas: período existente começa antes do novo checkout e termina depois do novo checkin
    private static final String SQL_CONFLITO =
        "SELECT 1 FROM reserva_quartos "
      + "WHERE id_quarto = ? AND data_checkin < ? AND data_checkout > ? LIMIT 1";

    // ===================== DEPENDÊNCIAS =====================

    private final QuartoDAO quartoDAO = new QuartoDAO();
    private final ReservaDAO reservaDAO = new ReservaDAO();

    // ===================== CREATE =====================

    public void inserir(ReservaQuartos rq) throws SQLException {
        validar(rq);

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {

            ps.setInt(1, rq.getQuarto().getId_quarto());
            ps.setInt(2, rq.getReserva().getId_reserva());
            ps.setFloat(3, rq.getPreco_diaria());
            ps.setInt(4, rq.getNum_hospede());
            ps.setFloat(5, rq.getValor_desconto());
            ps.setString(6, rq.getObs_hospedes());
            setDataOuNulo(ps, 7, rq.getData_checkin());
            setDataOuNulo(ps, 8, rq.getData_checkout());
            ps.setString(9, statusParaBanco(rq.getStatusReserva()));
            ps.executeUpdate();
        }
    }

    // ===================== READ =====================

    public List<ReservaQuartos> listar() throws SQLException {
        List<ReservaQuartos> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BASE);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(montarReservaQuartos(rs, null));
            }
        }
        return lista;
    }

    public ReservaQuartos buscarPorId(int idReserva, int idQuarto) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_BY_ID)) {

            ps.setInt(1, idReserva);
            ps.setInt(2, idQuarto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarReservaQuartos(rs, null);
                }
            }
        }
        return null;
    }

    // Quartos de uma reserva. A reserva é carregada UMA vez e reaproveitada em todas as linhas
    public List<ReservaQuartos> listarPorReserva(int idReserva) throws SQLException {
        List<ReservaQuartos> lista = new ArrayList<>();
        Reserva reserva = reservaDAO.buscarPorId(idReserva);

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_BY_RESERVA)) {

            ps.setInt(1, idReserva);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarReservaQuartos(rs, reserva));
                }
            }
        }
        return lista;
    }

    // Histórico de reservas de um quarto
    public List<ReservaQuartos> listarPorQuarto(int idQuarto) throws SQLException {
        List<ReservaQuartos> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_BY_QUARTO)) {

            ps.setInt(1, idQuarto);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarReservaQuartos(rs, null));
                }
            }
        }
        return lista;
    }

    public boolean existe(int idReserva, int idQuarto) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_EXISTE)) {

            ps.setInt(1, idReserva);
            ps.setInt(2, idQuarto);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // true se o quarto já tem reserva que cruza com o período informado
    public boolean temConflito(int idQuarto, Date checkin, Date checkout) throws SQLException {
        if (checkin == null || checkout == null) {
            throw new IllegalArgumentException("Informe as datas de check-in e check-out.");
        }

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_CONFLITO)) {

            ps.setInt(1, idQuarto);
            ps.setDate(2, paraSqlDate(checkout));
            ps.setDate(3, paraSqlDate(checkin));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ===================== UPDATE =====================

    // A chave (reserva + quarto) identifica a linha, então só os demais campos mudam
    public void atualizar(ReservaQuartos rq) throws SQLException {
        validar(rq);

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            ps.setFloat(1, rq.getPreco_diaria());
            ps.setInt(2, rq.getNum_hospede());
            ps.setFloat(3, rq.getValor_desconto());
            ps.setString(4, rq.getObs_hospedes());
            setDataOuNulo(ps, 5, rq.getData_checkin());
            setDataOuNulo(ps, 6, rq.getData_checkout());
            ps.setString(7, statusParaBanco(rq.getStatusReserva()));
            ps.setInt(8, rq.getReserva().getId_reserva());
            ps.setInt(9, rq.getQuarto().getId_quarto());
            ps.executeUpdate();
        }
    }

    // Atalho para confirmar, cancelar, fazer check-in etc., sem montar o objeto inteiro
    public void atualizarStatus(int idReserva, int idQuarto, StatusReserva status) throws SQLException {
        if (status == null) {
            throw new IllegalArgumentException("O status é obrigatório.");
        }

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_STATUS)) {

            ps.setString(1, statusParaBanco(status));
            ps.setInt(2, idReserva);
            ps.setInt(3, idQuarto);
            ps.executeUpdate();
        }
    }

    // ===================== DELETE =====================

    public void excluir(int idReserva, int idQuarto) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {

            ps.setInt(1, idReserva);
            ps.setInt(2, idQuarto);
            ps.executeUpdate();
        }
    }

    // Remove todos os quartos da reserva (útil antes de excluir a própria reserva)
    public void excluirPorReserva(int idReserva) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE_POR_RESERVA)) {

            ps.setInt(1, idReserva);
            ps.executeUpdate();
        }
    }

    // ===================== MÉTODOS AUXILIARES =====================

    // Se reservaJaCarregada != null, reaproveita em vez de consultar o banco de novo
    private ReservaQuartos montarReservaQuartos(ResultSet rs, Reserva reservaJaCarregada) throws SQLException {
        ReservaQuartos rq = new ReservaQuartos();

        Quarto quarto = quartoDAO.buscarPorId(rs.getInt("id_quarto"));
        rq.setQuarto(quarto);

        rq.setReserva(reservaJaCarregada != null
                ? reservaJaCarregada
                : reservaDAO.buscarPorId(rs.getInt("id_reserva")));

        rq.setPreco_diaria(rs.getFloat("preco_diaria"));
        rq.setNum_hospede(rs.getInt("num_hospede"));
        rq.setValor_desconto(rs.getFloat("valor_desconto")); // NULL no banco vira 0
        rq.setObs_hospedes(rs.getString("obs_hospedes"));
        rq.setData_checkin(rs.getDate("data_checkin"));      // java.sql.Date é um java.util.Date
        rq.setData_checkout(rs.getDate("data_checkout"));
        rq.setStatusReserva(statusDoBanco(rs.getString("status")));
        return rq;
    }

    // O model usa java.util.Date, o JDBC precisa de java.sql.Date
    private java.sql.Date paraSqlDate(Date data) {
        if (data instanceof java.sql.Date) {
            return (java.sql.Date) data;
        }
        return new java.sql.Date(data.getTime());
    }

    private void setDataOuNulo(PreparedStatement ps, int indice, Date data) throws SQLException {
        if (data != null) {
            ps.setDate(indice, paraSqlDate(data));
        } else {
            ps.setNull(indice, Types.DATE);
        }
    }

    // Mesma convenção do QuartoDAO: ENUM minúsculo no banco, constantes MAIÚSCULAS no Java
    private String statusParaBanco(StatusReserva status) {
        return status.name().toLowerCase();
    }

    private StatusReserva statusDoBanco(String valor) {
        return StatusReserva.valueOf(valor.toUpperCase());
    }

    // ===================== VALIDAÇÕES =====================

    private void validar(ReservaQuartos rq) {
        if (rq == null) {
            throw new IllegalArgumentException("Registro não pode ser nulo.");
        }
        if (rq.getQuarto() == null) {
            throw new IllegalArgumentException("É preciso informar o quarto.");
        }
        if (rq.getReserva() == null) {
            throw new IllegalArgumentException("É preciso informar a reserva.");
        }
        if (rq.getStatusReserva() == null) {
            throw new IllegalArgumentException("O status é obrigatório.");
        }
        if (rq.getPreco_diaria() <= 0) {
            throw new IllegalArgumentException("O preço da diária deve ser maior que zero.");
        }
        if (rq.getNum_hospede() <= 0) {
            throw new IllegalArgumentException("O número de hóspedes deve ser maior que zero.");
        }
        if (rq.getValor_desconto() < 0) {
            throw new IllegalArgumentException("O desconto não pode ser negativo.");
        }
        Date in = rq.getData_checkin();
        Date out = rq.getData_checkout();
        if (in != null && out != null && !out.after(in)) {
            throw new IllegalArgumentException("O check-out deve ser posterior ao check-in.");
        }
    }
}