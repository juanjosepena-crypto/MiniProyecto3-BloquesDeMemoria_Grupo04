package co.edu.univalle.poe.mvc.model;

public enum MEstadoBloque {
    /** Bloque boca abajo; su símbolo no es visible para el jugador. */
    OCULTO,
    /** Bloque seleccionado temporalmente durante el turno actual. */
    VOLTEADO,
    /** Bloque cuya pareja ya fue encontrada; permanece visible hasta el fin de la partida. */
    EMPAREJADO
}
