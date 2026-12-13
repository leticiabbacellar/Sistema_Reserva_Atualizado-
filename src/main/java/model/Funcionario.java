package model;

public class Funcionario {
	private int idFuncionario;
	private String nome;
	private String cargo;
	private String email;
	private String senha;
	
	public int getIdFuncionario() {
		return idFuncionario;
	}
	public void setIdFuncionario (int idFuncionario) {
		this.idFuncionario = idFuncionario;
	}
	
	public String getNome() {
		return nome;
	}
	
	public void setNome (String nome) {
		this.nome = nome;
	}
	
	public String getCargo() {
		return cargo;
	}
	
	public void setCargo (String cargo) {
		this.cargo = cargo;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email= email;
	}
	public String getSenha () {
		return senha;
	}
	public void setSenha(String senha) {
		this.senha = senha;
	}
}
