package cl.duoc.gamefix.dao;

import cl.duoc.gamefix.exception.PersistenciaException;
import cl.duoc.gamefix.model.Dispositivo;

import java.util.List;

/** Contrato de persistencia para los dispositivos gamer (Consola, PCGamer). */
public interface DispositivoDAO {

    List<Dispositivo> obtenerTodos() throws PersistenciaException;

    Dispositivo buscarPorCodigo(String codigo) throws PersistenciaException;

    void insertar(Dispositivo dispositivo) throws PersistenciaException;

    void actualizar(Dispositivo dispositivo) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}