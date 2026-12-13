package model;

import java.time.LocalDate;

public class Hospede {
	private int idHospede;
	private String nome_hospede;
	private String cpf;
	private String email_hospede;
	private String senha;
	private String telefone;
	private String endereco;
	private LocalDate data_nascimento;
	
	public int getIdHospede () {
		return idHospede;
	}
	public void setIdHospede(int idHospede) {
		this.idHospede= idHospede;
	}
	public String getNome_hospede() {
		return nome_hospede;
	}
	public void setNome_hospede(String nome_hospede) {
		this.nome_hospede = nome_hospede;
	}
	public String getCpf() {
		return cpf;
	}
	public void setCpf(String cpf) {
		this.cpf = cpf;
	}
	public String getEmail_hospede () {
		return email_hospede;
	}
	public void setEmail_hospede (String email_hospede) {
		this.email_hospede= email_hospede;
	}
	public String getSenha() {
		return senha;
	}
	public void setSenha(String senha) {
		this.senha = senha;
	}
	public String getTelefone() {
		return telefone;
	}
	public void setTelefone (String telefone){
		this.telefone = telefone;
	}
	public String getEndereco () {
		return endereco;
	}
	public void setEndereco(String endereco) {
		this.endereco = endereco;
	}
	public LocalDate getData_nascimento() {
		return data_nascimento;
	}
	public void setData_nascimento(LocalDate data_nascimento) {
		this.data_nascimento = data_nascimento;
	}
}
