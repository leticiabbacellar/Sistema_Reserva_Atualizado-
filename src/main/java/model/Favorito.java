package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Favorito {
	private Hospede hospede;
	private Tipo_Quarto tipo_quarto;
	private LocalDateTime data_favoritado;
	private LocalDate checkin_favoritado;
	private LocalDate  checkout_favoritado;
	
	public Hospede getHospede() {
		return hospede;
	}
	public void setHospede(Hospede hospede) {
		this.hospede = hospede;
	}
	public Tipo_Quarto getTipo_Quarto() {
		return tipo_quarto;
	}
	public void setTipo_Quarto(Tipo_Quarto tipo_quarto) {
		this.tipo_quarto = tipo_quarto;
	}
	public LocalDateTime getData_favoritado() {
		return data_favoritado;
	}
	public void setData_favoritado(LocalDateTime data_favoritado) {
		this.data_favoritado = data_favoritado;
	}
	public LocalDate getCheckin_favoritado() {
		return checkin_favoritado;
	}
	public void setCheckin_favoritado(LocalDate checkin_favoritado) {
		this.checkin_favoritado = checkin_favoritado;
	}
	public LocalDate getCheckout_favoritado() {
		return checkout_favoritado;
	}
	public void setCheckout_favoritado(LocalDate checkout_favoritado) {
		this.checkout_favoritado = checkout_favoritado;
	}
}
