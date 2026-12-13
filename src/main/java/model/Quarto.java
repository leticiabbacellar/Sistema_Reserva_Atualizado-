package model;

import utils.StatusQuarto;

public class Quarto {
	private int id_quarto;
	private int numero;
	private int andar;
	private StatusQuarto status;
	private Tipo_Quarto tipo_Quarto; 
	
	public int getId_quarto() {
		return id_quarto;
	}
	public void setId_quarto(int id_quarto) {
		this.id_quarto = id_quarto;
	}
	public int getNumero() {
		return numero;
	}
	public void setNumero(int numero) {
		this.numero = numero;
	}
	public int getAndar() {
		return andar;
	}
	public void setAndar(int andar) {
		this.andar = andar;
	}
	public StatusQuarto getStatus() {
		return status;
	}
	public void setStatus(StatusQuarto status) {
		this.status = status;
	}
	public Tipo_Quarto getTipo_Quarto() {
		return tipo_Quarto;
	}
	public void setTipo_Quarto(Tipo_Quarto tipo_Quarto) {
		this.tipo_Quarto = tipo_Quarto;
	}
}
