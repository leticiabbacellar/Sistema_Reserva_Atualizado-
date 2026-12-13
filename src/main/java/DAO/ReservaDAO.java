package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.Funcionario;
import model.Reserva;
import model.Servicos_Externos;
import utils.Conexao;

public class ReservaDAO {

    // ===================== CONSTANTES SQL =====================

    private static final String SELECT_BASE =
        "SELECT id_reserva, id_hospede, id_funcionario, valor_total, data_criada, id_externo "
      + "FROM reserva";

    private static final String SQL_INSERT =
        "INSERT INTO reserva (id_hospede, id_funcionario, valor_total, id_externo) "
      + "VALUES (?, ?, ?, ?)";

    private static final String SQL_UPDATE =
        "UPDATE reserva SET id_hospede = ?, id_funcionario = ?, valor_total = ?, id_externo = ? "
      + "WHERE id_reserva = ?";

    private static final String SQL_UPDATE_VALOR =
        "UPDATE reserva SET valor_total = ? WHERE id_reserva = ?";

    private static final String SQL_DELETE =
        "DELETE FROM reserva WHERE id_reserva = ?";

    private static final String SQL_BY_ID =
        SELECT_BASE + " WHERE id_reserva = ?";

    private static final String SQL_BY_HOSPEDE =
        SELECT_BASE + " WHERE id_hospede = ? ORDER BY data_criada DESC";

    private static final String SQL_BY_FUNCIONARIO =
        SELECT_BASE + " WHERE id_funcionario = ? ORDER BY data_criada DESC";

    // ===================== DEPENDÊNCIAS =====================

    private final HospedeDAO hospedeDAO = new HospedeDAO();
    private final FuncionarioDAO funcionarioDAO = new FuncionarioDAO();
    private final Servicos_ExternosDAO servicosExternosDAO = new Servicos_ExternosDAO();

    // ===================== CREATE =====================

    public void inserir(Reserva r) throws SQLException {
        validar(r);

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, r.getHospede().getIdHospede());
            setIntOuNulo(ps, 2, idFuncionario(r));
            ps.setFloat(3, r.getValor_total());
            setIntOuNulo(ps, 4, idExterno(r));
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    r.setId_reserva(rs.getInt(1));
                }
            }
        }
    }

    // ===================== READ =====================

    public List<Reserva> listar() throws SQLException {
        List<Reserva> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BASE);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(montarReserva(rs));
            }
        }
        return lista;
    }

    public Reserva buscarPorId(int id) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_BY_ID)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarReserva(rs);
                }
            }
        }
        return null;
    }

    public List<Reserva> listarPorHospede(int idHospede) throws SQLException {
        return listarPorParametro(SQL_BY_HOSPEDE, idHospede);
    }

    public List<Reserva> listarPorFuncionario(int idFuncionario) throws SQLException {
        return listarPorParametro(SQL_BY_FUNCIONARIO, idFuncionario);
    }

    // ===================== UPDATE =====================

    public void atualizar(Reserva r) throws SQLException {
        validar(r);

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            ps.setInt(1, r.getHospede().getIdHospede());
            setIntOuNulo(ps, 2, idFuncionario(r));
            ps.setFloat(3, r.getValor_total());
            setIntOuNulo(ps, 4, idExterno(r));
            ps.setInt(5, r.getId_reserva());
            ps.executeUpdate();
        }
    }

    
    public void atualizarValorTotal(int idReserva, float valorTotal) throws SQLException {
        if (valorTotal < 0) {
            throw new IllegalArgumentException("O valor total não pode ser negativo.");
        }

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_VALOR)) {

            ps.setFloat(1, valorTotal);
            ps.setInt(2, idReserva);
            ps.executeUpdate();
        }
    }

    // ===================== DELETE =====================

    public void excluir(int idReserva) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {

            ps.setInt(1, idReserva);
            ps.executeUpdate();
        }
    }

    // ===================== MÉTODOS AUXILIARES =====================

    private List<Reserva> listarPorParametro(String sql, int parametro) throws SQLException {
        List<Reserva> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarReserva(rs));
                }
            }
        }
        return lista;
    }

    private Reserva montarReserva(ResultSet rs) throws SQLException {
        Reserva r = new Reserva();
        r.setId_reserva(rs.getInt("id_reserva"));
        r.setHospede(hospedeDAO.buscarPorId(rs.getInt("id_hospede")));
        r.setValor_total(rs.getFloat("valor_total")); 

    
        int idFuncionario = rs.getInt("id_funcionario");
        if (!rs.wasNull()) {
            r.setFuncionario(funcionarioDAO.buscarPorId(idFuncionario));
        }


        int idExterno = rs.getInt("id_externo");
        if (!rs.wasNull()) {
            r.setServicos_Externos(servicosExternosDAO.buscarPorId(idExterno));
        }

        Timestamp data = rs.getTimestamp("data_criada");
        if (data != null) {
            r.setData_criada(data.toLocalDateTime());
        }
        return r;
    }

  
    private Integer idFuncionario(Reserva r) {
        Funcionario f = r.getFuncionario();
        return (f != null) ? f.getIdFuncionario() : null;
    }

    private Integer idExterno(Reserva r) {
        Servicos_Externos s = r.getServicos_Externos();
        return (s != null) ? s.getId_externo() : null;
    }

    private void setIntOuNulo(PreparedStatement ps, int indice, Integer valor) throws SQLException {
        if (valor != null) {
            ps.setInt(indice, valor);
        } else {
            ps.setNull(indice, Types.INTEGER);
        }
    }

    // ===================== VALIDAÇÕES =====================

    private void validar(Reserva r) {
        if (r == null) {
            throw new IllegalArgumentException("Reserva não pode ser nula.");
        }
        if (r.getHospede() == null) {
            throw new IllegalArgumentException("A reserva precisa estar vinculada a um hóspede.");
        }
        if (r.getValor_total() < 0) {
            throw new IllegalArgumentException("O valor total não pode ser negativo.");
        }
    }
}