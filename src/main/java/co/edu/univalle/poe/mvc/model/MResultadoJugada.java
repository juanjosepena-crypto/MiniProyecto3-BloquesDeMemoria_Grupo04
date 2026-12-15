package co.edu.univalle.poe.mvc.model;

public enum MResultadoJugada {
    /** ; su símbolo no es visible para el jugador. */
    IGNORADA,
    /** Bloque 1 volteado, en espera del 2do **/
    PRIMER_BLOQUE_VOLTEADO,
    /** Bloque 1 == Bloque 2 **/
    EMPAREJADO,
    /** Bloque 1 != Bloque 2 **/
    NO_COINCIDEN,
    /** Todos los bloques emparejados. Fin del juego **/
    PARTIDA_COMPLETADA,
    /** Bloque 1 == Bloque 2 (Yupi) **/
    PAREJA_ENCONTRADA
}
