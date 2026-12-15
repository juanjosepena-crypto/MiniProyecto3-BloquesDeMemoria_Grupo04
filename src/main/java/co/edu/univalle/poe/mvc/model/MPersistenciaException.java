package co.edu.univalle.poe.mvc.model;

import java.io.Serial;

/** Problema al guardar o recuperar una partida. Su mensaje se puede mostrar al jugador. */
public class MPersistenciaException extends Exception {

    @Serial //Recomendación del editor de código
    private static final long serialVersionUID = 1L;

    public enum TipoError {
        NO_EXISTE,
        ERROR_ESCRITURA,
        ERROR_LECTURA,
        ARCHIVO_INVALIDO
    }

    private final TipoError tipoError;

    public MPersistenciaException(TipoError tipoError, String mensaje, Throwable causa) {
        super(mensaje, causa);
        this.tipoError = tipoError;
    }

    public TipoError getTipoError() {
        return tipoError;
    }
}
