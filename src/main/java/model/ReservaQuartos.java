package model;

import java.util.Date;

import utils.StatusReserva;

public class ReservaQuartos {
	private Quarto quarto;
	private Reserva reserva;
	private float preco_diaria;
	private int num_hospede; 
	private float valor_desconto; 
	private String obs_hospedes;
	private Date data_checkin; 
	private Date data_checkout; 
	private StatusReserva statusreserva; 
	
	public Quarto getQuarto() {
		return quarto; 
	}
	public void setQuarto (Quarto quarto) {
		this.quarto = quarto;
	}
	public Reserva getReserva() {
		return reserva;
	}
	public void setReserva(Reserva reserva) {
		this.reserva = reserva;
	}
	public float getPreco_diaria() {
		return preco_diaria;
	}
	public void setPreco_diaria(float preco_diaria) {
		this.preco_diaria = preco_diaria;
	}
	public int getNum_hospede() {
		return num_hospede;
	}
	public void setNum_hospede(int num_hospede) {
		this.num_hospede = num_hospede;
	}
	public float getValor_desconto() {
		return valor_desconto;
	}
	public void setValor_desconto(float valor_desconto) {
		this.valor_desconto = valor_desconto;
	}
	public String getObs_hospedes() {
		return obs_hospedes;
	}
	public void setObs_hospedes(String obs_hospedes) {
		this.obs_hospedes = obs_hospedes;
	}
	public Date getData_checkin () {
		return data_checkin;
	}
	public void setData_checkin(Date data_checkin) {
		this.data_checkin = data_checkin;
	}
	public Date getData_checkout () {
		return data_checkout;
	}
	public void setData_checkout(Date data_checkout) {
		this.data_checkout = data_checkout;
	}
	public StatusReserva getStatusReserva() {
		return statusreserva;
	}
	public void setStatusReserva(StatusReserva statusreserva) {
		this.statusreserva = statusreserva; 
	}
}
