package DAO;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Hospede;
import utils.Conexao;

public class HospedeDAO {

    // ===================== CONSTANTES SQL =====================

    private static final String SELECT_BASE =
        "SELECT id_hospede, nome_hospede, cpf, email_hospede, senha, telefone, endereco, data_nascimento "
      + "FROM hospede";

    private static final String SQL_INSERT =
        "INSERT INTO hospede (nome_hospede, cpf, email_hospede, senha, telefone, endereco, data_nascimento) "
      + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
        "UPDATE hospede SET nome_hospede = ?, cpf = ?, email_hospede = ?, senha = ?, "
      + "telefone = ?, endereco = ?, data_nascimento = ? WHERE id_hospede = ?";

    private static final String SQL_DELETE =
        "DELETE FROM hospede WHERE id_hospede = ?";

    private static final String SQL_BY_ID =
        SELECT_BASE + " WHERE id_hospede = ?";

    private static final String SQL_BY_CPF =
        SELECT_BASE + " WHERE cpf = ?";

    private static final String SQL_BY_EMAIL =
        SELECT_BASE + " WHERE email_hospede = ?";

    private static final String SQL_EXISTE_CPF =
        "SELECT 1 FROM hospede WHERE cpf = ? LIMIT 1";

    private static final String SQL_EXISTE_EMAIL =
        "SELECT 1 FROM hospede WHERE email_hospede = ? LIMIT 1";

    // ===================== CREATE =====================

    public void inserir(Hospede h) throws SQLException {
        validar(h);

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, h.getNome_hospede());
            ps.setString(2, h.getCpf());
            ps.setString(3, h.getEmail_hospede());
            ps.setString(4, h.getSenha());
            ps.setString(5, h.getTelefone());
            ps.setString(6, h.getEndereco());
            setDataOuNulo(ps, 7, h.getData_nascimento());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    h.setIdHospede(rs.getInt(1));
                }
            }
        }
    }

    // ===================== READ =====================

    public List<Hospede> listar() throws SQLException {
        List<Hospede> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BASE);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(montarHospede(rs));
            }
        }
        return lista;
    }

    public Hospede buscarPorId(int id) throws SQLException {
        return buscarUnico(SQL_BY_ID, id);
    }

    public Hospede buscarPorCpf(String cpf) throws SQLException {
        return buscarUnico(SQL_BY_CPF, cpf);
    }

    public Hospede buscarPorEmail(String email) throws SQLException {
        return buscarUnico(SQL_BY_EMAIL, email);
    }

    public boolean existePorCpf(String cpf) throws SQLException {
        return existe(SQL_EXISTE_CPF, cpf);
    }

    public boolean existePorEmail(String email) throws SQLException {
        return existe(SQL_EXISTE_EMAIL, email);
    }

    // ===================== UPDATE =====================

    public void atualizar(Hospede h) throws SQLException {
        validar(h);

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            ps.setString(1, h.getNome_hospede());
            ps.setString(2, h.getCpf());
            ps.setString(3, h.getEmail_hospede());
            ps.setString(4, h.getSenha());
            ps.setString(5, h.getTelefone());
            ps.setString(6, h.getEndereco());
            setDataOuNulo(ps, 7, h.getData_nascimento());
            ps.setInt(8, h.getIdHospede());
            ps.executeUpdate();
        }
    }

    // ===================== DELETE =====================

    public void excluir(int idHospede) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {

            ps.setInt(1, idHospede);
            ps.executeUpdate();
        }
    }

    // ===================== MÉTODOS AUXILIARES =====================

    // Busca por qualquer parâmetro String (cpf, e-mail)
    private Hospede buscarUnico(String sql, String parametro) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarHospede(rs);
                }
            }
        }
        return null;
    }

    // Sobrecarga para busca por ID
    private Hospede buscarUnico(String sql, int parametro) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarHospede(rs);
                }
            }
        }
        return null;
    }

    private boolean existe(String sql, String parametro) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Hospede montarHospede(ResultSet rs) throws SQLException {
        Hospede h = new Hospede();
        h.setIdHospede(rs.getInt("id_hospede"));
        h.setNome_hospede(rs.getString("nome_hospede"));
        h.setCpf(rs.getString("cpf"));
        h.setEmail_hospede(rs.getString("email_hospede"));
        h.setSenha(rs.getString("senha"));
        h.setTelefone(rs.getString("telefone"));
        h.setEndereco(rs.getString("endereco"));

        Date dataNasc = rs.getDate("data_nascimento");
        if (dataNasc != null) {
            h.setData_nascimento(dataNasc.toLocalDate());
        }
        return h;
    }

    // data_nascimento aceita NULL
    private void setDataOuNulo(PreparedStatement ps, int indice, LocalDate data) throws SQLException {
        if (data != null) {
            ps.setDate(indice, Date.valueOf(data));
        } else {
            ps.setNull(indice, Types.DATE);
        }
    }

    // ===================== VALIDAÇÕES =====================

    // Espelha os limites e NOT NULL da tabela
    private void validar(Hospede h) {
        if (h == null) {
            throw new IllegalArgumentException("Hóspede não pode ser nulo.");
        }
        if (h.getNome_hospede() == null || h.getNome_hospede().isBlank() || h.getNome_hospede().length() > 100) {
            throw new IllegalArgumentException("O nome é obrigatório e deve ter até 100 caracteres.");
        }
        if (h.getCpf() == null || !h.getCpf().matches("\\d{11}")) {
            throw new IllegalArgumentException("O CPF é obrigatório e deve ter 11 dígitos (somente números).");
        }
        if (h.getEmail_hospede() != null && h.getEmail_hospede().length() > 100) {
            throw new IllegalArgumentException("O e-mail deve ter até 100 caracteres.");
        }
        if (h.getSenha() == null || h.getSenha().isEmpty() || h.getSenha().length() > 20) {
            throw new IllegalArgumentException("A senha é obrigatória e deve ter até 20 caracteres.");
        }
        if (h.getTelefone() != null && h.getTelefone().length() > 20) {
            throw new IllegalArgumentException("O telefone deve ter até 20 caracteres.");
        }
        if (h.getEndereco() != null && h.getEndereco().length() > 255) {
            throw new IllegalArgumentException("O endereço deve ter até 255 caracteres.");
        }
    }
}