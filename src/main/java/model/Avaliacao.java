package model;

import java.time.LocalDateTime;

public class Avaliacao {
	private int id_avaliacao;
	private Reserva reserva; 
	private int nota;
	private String comentario;
	private LocalDateTime data_avaliacao;
	public int getId_avaliacao() {
		return id_avaliacao;
	}
	public void setId_avaliacao(int id_avaliacao) {
		this.id_avaliacao = id_avaliacao;
	}
	public Reserva getReserva() {
		return reserva;
	}
	public void setReserva(Reserva reserva) {
		this.reserva = reserva;
	}
	public int getNota() {
		return nota;
	}
	public void setNota(int nota) {
		this.nota = nota;
	}
	public String getComentario() {
		return comentario;
	}
	public void setComentario(String comentario) {
		this.comentario = comentario;
	}
	public LocalDateTime getData_avaliacao() {
		return data_avaliacao;
	}
	public void setData_avaliacao(LocalDateTime data_avaliacao) {
		this.data_avaliacao = data_avaliacao;
	}
}
