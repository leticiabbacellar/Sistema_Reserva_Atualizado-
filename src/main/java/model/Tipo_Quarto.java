package model;

public class Tipo_Quarto {
	private int id_tipo_q;
	private String nome_tq;
	private String descricao;
	private int capacidade;
	private float preco_diaria;
	
	public int getId_tipo_q() {
		return id_tipo_q;
	}
	public void setId_tipo_q(int id_tipo_q) {
		this.id_tipo_q = id_tipo_q;
	}
	public String getNome_tq() {
		return nome_tq;
	}
	public void setNome_tq(String nome_tq) {
		this.nome_tq = nome_tq;
	}
	public String getDescricao() {
		return descricao;
	}
	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}
	public int getCapacidade() {
		return capacidade;
	}
	public void setCapacidade(int capacidade) {
		this.capacidade = capacidade;
	}
	public float getPreco_diaria() {
		return preco_diaria;
	}
	public void setPreco_diaria(float preco_diaria) {
		this.preco_diaria = preco_diaria;
	}
		
	
}
