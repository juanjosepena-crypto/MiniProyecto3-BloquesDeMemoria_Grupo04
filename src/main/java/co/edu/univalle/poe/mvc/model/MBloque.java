package co.edu.univalle.poe.mvc.model;

import java.io.Serial;
import java.io.Serializable;

public class MBloque implements Serializable {

    @Serial //Recomendación del editor de código
    private static final long serialVersionUID = 1L;

    private final int fila;
    private final int columna;
    private final String simbolo;
    private MEstadoBloque estado;

    public MBloque(int fila, int columna, String simbolo,  MEstadoBloque estado) {
        this.fila = fila;
        this.columna = columna;
        this.simbolo = simbolo;
        this.estado = estado;
    }

    //Requerido para MJuegoMemoria (Estado no varía al iniciar juego, aparte debería estar oculto)
    public MBloque(int fila, int columna, String simbolo) {
        this.fila = fila;
        this.columna = columna;
        this.simbolo = simbolo;
        this.estado = MEstadoBloque.OCULTO;
    }


    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    public String getSimbolo() {
        return simbolo;
    }

    public MEstadoBloque getEstado() {
        return estado;
    }

    public boolean estaOculto() {
        return estado == MEstadoBloque.OCULTO;
    }

    public boolean estaVolteado() {
        return estado == MEstadoBloque.VOLTEADO;
    }

    public boolean estaEmparejado() {
        return estado == MEstadoBloque.EMPAREJADO;
    }

    public void voltear() {
        if (estaOculto()) {
            this.estado = MEstadoBloque.VOLTEADO;
        }
    }

    public void ocultar() {
        if (estaVolteado()) {
            this.estado = MEstadoBloque.OCULTO;
        }
    }

    public void emparejar() {
        this.estado = MEstadoBloque.EMPAREJADO;
    }

    public MBloque copiar() {
        return new MBloque(fila, columna, simbolo, estado);
    }

}
