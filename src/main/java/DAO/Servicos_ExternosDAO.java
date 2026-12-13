package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Servicos_Externos;
import utils.Conexao;

public class Servicos_ExternosDAO {
	public void inserir(Servicos_Externos se) throws SQLException {
		String sql = "INSERT INTO Servicos_Externos (nome_externo) VALUES (?)";
		try (Connection conn = Conexao.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, se.getNome_externo());
			
			ps.executeUpdate();
		}
	}

	public List<Servicos_Externos> listar() throws SQLException {
		List<Servicos_Externos> lista = new ArrayList<>();
		String sql = "SELECT * FROM Servicos_Externos";
		try (Connection conn = Conexao.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				Servicos_Externos se = new Servicos_Externos();
				se.setId_externo(rs.getInt("id_externo"));
				se.setNome_externo(rs.getString("nome_externo"));
				

			lista.add(se);
		}
	} return lista;

	}

	public void atualizar(Servicos_Externos se) throws SQLException {
		String sql = "UPDATE Servicos_Externos SET nome_externo=? WHERE id_externo=?";
		try (Connection conn = Conexao.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, se.getNome_externo());
			ps.setInt(2, se.getId_externo());
			ps.executeUpdate();
		}
	}

	public void excluir(int id_externo) throws SQLException {
		String sql = "DELETE FROM Servicos_Externos WHERE id_externo=?";
		try (Connection conn = Conexao.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, id_externo);
			ps.executeUpdate();
		}
	}
	
	public Servicos_Externos buscarPorId(int id_externo) throws SQLException {
	    String sql = "SELECT * FROM Servicos_Externos WHERE id_externo = ?";
	    try (Connection conn = Conexao.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {
	        ps.setInt(1, id_externo);
	        try (ResultSet rs = ps.executeQuery()) {
	            if (rs.next()) {
	            	Servicos_Externos se = new Servicos_Externos();
	                se.setId_externo(rs.getInt("id_externo"));
	                se.setNome_externo(rs.getString("nome_externo"));
	               
	                return se;
	            }
	        }
	    }
	    return null;
	}
}
