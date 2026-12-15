package co.edu.univalle.poe.mvc.model;

public enum MResultadoJugada {
    /** Selección no válida (bloque ya visible, pausa o partida terminada). No cuenta como jugada. */
    IGNORADA,
    /** Bloque 1 volteado, en espera del 2do **/
    PRIMER_BLOQUE_VOLTEADO,
    /** Bloque 1 == Bloque 2 **/
    PAREJA_ENCONTRADA,
    /** Bloque 1 != Bloque 2 **/
    NO_COINCIDEN,
    /** Todos los bloques emparejados. Fin del juego **/
    PARTIDA_COMPLETADA
}
