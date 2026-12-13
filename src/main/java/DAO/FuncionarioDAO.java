package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Funcionario;
import utils.Conexao;

public class FuncionarioDAO {

    // ===================== CONSTANTES SQL =====================

    private static final String SELECT_BASE =
        "SELECT id_funcionario, nome, cargo, email, senha FROM funcionario";

    private static final String SQL_INSERT =
        "INSERT INTO funcionario (nome, cargo, email, senha) VALUES (?, ?, ?, ?)";

    private static final String SQL_UPDATE =
        "UPDATE funcionario SET nome = ?, cargo = ?, email = ?, senha = ? WHERE id_funcionario = ?";

    private static final String SQL_DELETE =
        "DELETE FROM funcionario WHERE id_funcionario = ?";

    private static final String SQL_BY_ID =
        SELECT_BASE + " WHERE id_funcionario = ?";

    private static final String SQL_BY_EMAIL =
        SELECT_BASE + " WHERE email = ?";

    private static final String SQL_EXISTE_EMAIL =
        "SELECT 1 FROM funcionario WHERE email = ? LIMIT 1";

    // ===================== CREATE =====================

    public void inserir(Funcionario f) throws SQLException {
        validar(f);

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, f.getNome());
            ps.setString(2, f.getCargo());
            ps.setString(3, f.getEmail());
            ps.setString(4, f.getSenha());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    f.setIdFuncionario(rs.getInt(1));
                }
            }
        }
    }

    // ===================== READ =====================

    public List<Funcionario> listar() throws SQLException {
        List<Funcionario> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BASE);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(montarFuncionario(rs));
            }
        }
        return lista;
    }

    public Funcionario buscarPorId(int id) throws SQLException {
        return buscarUnico(SQL_BY_ID, id);
    }

    public Funcionario buscarPorEmail(String email) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_BY_EMAIL)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarFuncionario(rs);
                }
            }
        }
        return null;
    }

    public boolean existePorEmail(String email) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_EXISTE_EMAIL)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ===================== UPDATE =====================

    public void atualizar(Funcionario f) throws SQLException {
        validar(f);

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            ps.setString(1, f.getNome());
            ps.setString(2, f.getCargo());
            ps.setString(3, f.getEmail());
            ps.setString(4, f.getSenha());
            ps.setInt(5, f.getIdFuncionario());
            ps.executeUpdate();
        }
    }

    // ===================== DELETE =====================

    public void excluir(int idFuncionario) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {

            ps.setInt(1, idFuncionario);
            ps.executeUpdate();
        }
    }

    // ===================== MÉTODOS AUXILIARES =====================

    private Funcionario buscarUnico(String sql, int parametro) throws SQLException {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarFuncionario(rs);
                }
            }
        }
        return null;
    }

    private Funcionario montarFuncionario(ResultSet rs) throws SQLException {
        Funcionario f = new Funcionario();
        f.setIdFuncionario(rs.getInt("id_funcionario"));
        f.setNome(rs.getString("nome"));
        f.setCargo(rs.getString("cargo"));
        f.setEmail(rs.getString("email"));
        f.setSenha(rs.getString("senha"));
        return f;
    }

    // ===================== VALIDAÇÕES =====================

    // Espelha os limites e NOT NULL da tabela
    private void validar(Funcionario f) {
        if (f == null) {
            throw new IllegalArgumentException("Funcionário não pode ser nulo.");
        }
        if (f.getNome() == null || f.getNome().isBlank() || f.getNome().length() > 100) {
            throw new IllegalArgumentException("O nome é obrigatório e deve ter até 100 caracteres.");
        }
        if (f.getCargo() == null || f.getCargo().isBlank() || f.getCargo().length() > 50) {
            throw new IllegalArgumentException("O cargo é obrigatório e deve ter até 50 caracteres.");
        }
        if (f.getEmail() != null && f.getEmail().length() > 100) {
            throw new IllegalArgumentException("O e-mail deve ter até 100 caracteres.");
        }
        if (f.getSenha() == null || f.getSenha().isEmpty() || f.getSenha().length() > 20) {
            throw new IllegalArgumentException("A senha é obrigatória e deve ter até 20 caracteres.");
        }
    }
}