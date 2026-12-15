package co.edu.univalle.poe.mvc.model;

import co.edu.univalle.poe.mvc.model.MPersistenciaException.TipoError;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/** Guarda y recupera una única partida en un archivo binario. */
public class MGestorPersistencia {

    public static final String NOMBRE_ARCHIVO_POR_DEFECTO = "bloques_memoria.dat";

    private final Path rutaArchivo;

    /** Usa la carpeta personal del usuario, para encontrar la partida sin importar desde dónde se ejecute. */
    public MGestorPersistencia() {
        this(Paths.get(System.getProperty("user.home"), NOMBRE_ARCHIVO_POR_DEFECTO));
    }

    public MGestorPersistencia(Path rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    public boolean existePartidaGuardada() {
        return Files.exists(rutaArchivo);
    }

    /** Escribe primero en un archivo temporal: si algo falla, se conserva la partida guardada antes. */
    public void guardarPartida(MEstadoPartida estado) throws MPersistenciaException {
        Path temporal = rutaArchivo.resolveSibling(rutaArchivo.getFileName() + ".tmp");
        try {
            try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(temporal))) {
                salida.writeObject(estado);
            }
            Files.move(temporal, rutaArchivo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new MPersistenciaException(TipoError.ERROR_ESCRITURA, "No se pudo guardar la partida.", e);
        }
    }

    public MEstadoPartida cargarPartida() throws MPersistenciaException {
        if (!existePartidaGuardada()) {
            throw new MPersistenciaException(TipoError.NO_EXISTE, "No hay una partida guardada.", null);
        }

        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(rutaArchivo))) {
            Object objeto = entrada.readObject();
            if (!(objeto instanceof MEstadoPartida)) {
                throw archivoInvalido(null);
            }
            MEstadoPartida estado = (MEstadoPartida) objeto;
            estado.validar();
            return estado;
        } catch (ObjectStreamException | EOFException | ClassNotFoundException | RuntimeException e) {
            throw archivoInvalido(e); //El archivo se pudo abrir, pero su contenido no es una partida
        } catch (IOException e) {
            throw new MPersistenciaException(TipoError.ERROR_LECTURA, "No se pudo leer la partida guardada.", e);
        }
    }

    private MPersistenciaException archivoInvalido(Throwable causa) {
        return new MPersistenciaException(TipoError.ARCHIVO_INVALIDO,
                "El archivo de la partida guardada no es válido. Puedes iniciar una partida nueva.", causa);
    }
}
