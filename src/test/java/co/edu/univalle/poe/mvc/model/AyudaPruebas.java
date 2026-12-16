package co.edu.univalle.poe.mvc.model;

/** Utilidades compartidas por las pruebas: buscan bloques y juegan intentos sobre el modelo. */
public final class AyudaPruebas {

    private AyudaPruebas() {
    }

    public static MJuegoMemoria nuevaPartida(MNivelDificultad nivel) {
        MJuegoMemoria juego = new MJuegoMemoria();
        juego.iniciarNuevaPartida(nivel);
        return juego;
    }

    /** Busca un bloque oculto con el mismo símbolo que la referencia, o con otro. Sin referencia, da el primero. */
    public static MBloque buscarOculto(MJuegoMemoria juego, MBloque referencia, boolean mismoSimbolo) {
        for (int f = 0; f < juego.getNivel().getFilas(); f++) {
            for (int c = 0; c < juego.getNivel().getColumnas(); c++) {
                MBloque bloque = juego.getBloque(f, c);
                if (bloque.estaOculto() && bloque != referencia && (referencia == null
                        || bloque.getSimbolo().equals(referencia.getSimbolo()) == mismoSimbolo)) {
                    return bloque;
                }
            }
        }
        throw new IllegalStateException("No se encontró el bloque buscado");
    }

    public static MResultadoJugada seleccionar(MJuegoMemoria juego, MBloque bloque) {
        return juego.seleccionarBloque(bloque.getFila(), bloque.getColumna());
    }

    public static MResultadoJugada encontrarPareja(MJuegoMemoria juego) {
        MBloque primero = buscarOculto(juego, null, true);
        MBloque pareja = buscarOculto(juego, primero, true);
        seleccionar(juego, primero);
        return seleccionar(juego, pareja);
    }

    public static void fallarUnIntento(MJuegoMemoria juego) {
        MBloque primero = buscarOculto(juego, null, true);
        MBloque distinto = buscarOculto(juego, primero, false);
        seleccionar(juego, primero);
        seleccionar(juego, distinto);
        juego.finalizarPausaDesacierto();
    }
}
