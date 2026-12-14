package co.edu.univalle.poe.mvc.model;

public enum MNivelDificultad { //Niveles con características propias, características "finales" (no modificables)

    FACIL("Fácil", 2, 4),
    INTERMEDIO("Intermedio", 4, 4),
    AVANZADO("Avanzado", 4, 6);
    /*    GODLIKE("Godlike", 6, 6); */ //Se agregan niveles de dificultad a partir de comas

    private final String nombre;
    private final int filas;
    private final int columnas;

    MNivelDificultad(String nombre, int filas, int columnas) {
        this.nombre = nombre;
        this.filas = filas;
        this.columnas = columnas;
    }

    public String getNombre() {
        return nombre;
    }

    public int getFilas() {
        return filas;
    }

    public int getColumnas() {
        return columnas;
    }

    public int getTotalBloques() {
        return filas * columnas;
    }

    public int getTotalParejas() {
        return getTotalBloques() / 2;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
