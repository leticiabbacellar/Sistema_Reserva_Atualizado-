package model;

import java.time.LocalDateTime;


public class Reserva {
	private int id_reserva;
	private Hospede hospede;
	private Funcionario funcionario; 
	private float valor_total;
	private LocalDateTime data_criada;
	private Servicos_Externos servicos_Externos;
	
	public int getId_reserva() {
		return id_reserva;
	}
	public void setId_reserva(int id_reserva) {
		this.id_reserva = id_reserva;
	}
	public Hospede getHospede() {
		return hospede;
	}
	public void setHospede(Hospede hospede) {
		this.hospede = hospede;
	}
	public Funcionario getFuncionario() {
		return funcionario;
	}
	public void setFuncionario(Funcionario funcionario) {
		this.funcionario = funcionario;
	}
	public float getValor_total() {
		return valor_total;
	}
	public void setValor_total(float valor_total) {
		this.valor_total = valor_total;
	}
	public LocalDateTime getData_criada() {
		return data_criada;
	}
	public void setData_criada(LocalDateTime data_criada) {
		this.data_criada = data_criada;
	}
	public Servicos_Externos getServicos_Externos() {
		return servicos_Externos;
	}
	public void setServicos_Externos(Servicos_Externos servicos_Externos) {
		this.servicos_Externos = servicos_Externos;
	}
	
}
