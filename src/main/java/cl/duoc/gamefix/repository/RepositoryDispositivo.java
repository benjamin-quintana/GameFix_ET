package cl.duoc.gamefix.repository;

import cl.duoc.gamefix.dao.ClienteDAO;
import cl.duoc.gamefix.dao.DispositivoDAO;
import cl.duoc.gamefix.exception.PersistenciaException;
import cl.duoc.gamefix.exception.ReglaNegocioException;
import cl.duoc.gamefix.model.Cliente;
import cl.duoc.gamefix.model.Dispositivo;
import cl.duoc.gamefix.model.EstadoReparacion;
import cl.duoc.gamefix.model.IGarantizable;
import cl.duoc.gamefix.model.TipoDispositivo;

import java.util.List;

/** Coordina las reglas de negocio de GameFix antes de persistir en base de datos. */
public class RepositoryDispositivo {

    // Constantes de negocio definidas en la propuesta (R2 y R3)
    private static final int MAX_DISPOSITIVOS_POR_CLIENTE = 3;
    private static final int MAX_CONSOLAS_ACTIVAS = 5;
    private static final int MAX_PC_GAMER_ACTIVOS = 5;

    private final ClienteDAO clienteDAO;
    private final DispositivoDAO dispositivoDAO;

    public RepositoryDispositivo(ClienteDAO clienteDAO, DispositivoDAO dispositivoDAO) {
        this.clienteDAO = clienteDAO;
        this.dispositivoDAO = dispositivoDAO;
    }

    // -------------------- Operaciones de Cliente --------------------

    public List<Cliente> listarClientes() throws PersistenciaException {
        return clienteDAO.obtenerTodos();
    }

    public void registrarCliente(Cliente cliente) throws PersistenciaException, ReglaNegocioException {
        if (clienteDAO.buscarPorRut(cliente.getRut()) != null) {
            throw new ReglaNegocioException("Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".");
        }
        clienteDAO.insertar(cliente);
    }

    public void actualizarCliente(Cliente cliente) throws PersistenciaException, ReglaNegocioException {
        if (clienteDAO.buscarPorRut(cliente.getRut()) == null) {
            throw new ReglaNegocioException("No existe un cliente con el RUT " + cliente.getRut() + ".");
        }
        clienteDAO.actualizar(cliente);
    }

    public void eliminarCliente(String rut) throws PersistenciaException, ReglaNegocioException {
        boolean tieneDispositivos = dispositivoDAO.obtenerTodos().stream()
                .anyMatch(d -> d.getCliente().getRut().equals(rut));
        if (tieneDispositivos) {
            throw new ReglaNegocioException("No se puede eliminar el cliente porque tiene dispositivos asociados.");
        }
        clienteDAO.eliminar(rut);
    }

    // -------------------- Operaciones de Dispositivo --------------------

    public List<Dispositivo> listarDispositivos() throws PersistenciaException {
        return dispositivoDAO.obtenerTodos();
    }

    // Valida unicidad de código (C5), cupo por cliente (R2) y capacidad por tipo (R3)
    public void registrarDispositivo(Dispositivo nuevo) throws PersistenciaException, ReglaNegocioException {
        if (dispositivoDAO.buscarPorCodigo(nuevo.getCodigo()) != null) {
            throw new ReglaNegocioException("El código " + nuevo.getCodigo() + " ya está registrado.");
        }

        List<Dispositivo> existentes = dispositivoDAO.obtenerTodos();
        validarLimiteCliente(existentes, nuevo.getCliente(), null);
        validarCapacidadPorTipo(existentes, nuevo.getTipo());

        // C6: todo dispositivo nuevo se registra obligatoriamente en estado Recibido
        nuevo.setEstado(EstadoReparacion.RECIBIDO);
        dispositivoDAO.insertar(nuevo);
    }

    // Valida inmutabilidad de código/tipo (C5), orden de estados (C6) y límite R2 si cambia el cliente
    public void actualizarDispositivo(Dispositivo modificado) throws PersistenciaException, ReglaNegocioException {
        Dispositivo actual = dispositivoDAO.buscarPorCodigo(modificado.getCodigo());
        if (actual == null) {
            throw new ReglaNegocioException("No existe el dispositivo con código " + modificado.getCodigo() + ".");
        }
        if (actual.getTipo() != modificado.getTipo()) {
            throw new ReglaNegocioException("No está permitido modificar el tipo de un dispositivo registrado.");
        }
        if (!actual.getEstado().puedeCambiarA(modificado.getEstado())) {
            throw new ReglaNegocioException("Transición de estado inválida: de "
                    + actual.getEstado() + " no puede pasar a " + modificado.getEstado() + ".");
        }

        if (!actual.getCliente().equals(modificado.getCliente())) {
            validarLimiteCliente(dispositivoDAO.obtenerTodos(), modificado.getCliente(), actual.getCodigo());
        }

        dispositivoDAO.actualizar(modificado);
    }

    // Avanza un paso en el ciclo Recibido -> Diagnosticado -> En reparación -> Reparado -> Entregado (C6)
    public EstadoReparacion avanzarEstado(String codigo) throws PersistenciaException, ReglaNegocioException {
        Dispositivo dispositivo = dispositivoDAO.buscarPorCodigo(codigo);
        if (dispositivo == null) {
            throw new ReglaNegocioException("No existe el dispositivo con código " + codigo + ".");
        }
        EstadoReparacion siguiente = dispositivo.getEstado().siguiente();
        if (siguiente == null) {
            throw new ReglaNegocioException("El dispositivo " + codigo + " ya fue entregado y no admite más cambios.");
        }
        dispositivo.setEstado(siguiente);
        dispositivoDAO.actualizar(dispositivo);
        return siguiente;
    }

    // Activa garantía extendida evaluando polimórficamente IGarantizable (C3)
    public void activarGarantiaExtendida(String codigo) throws PersistenciaException, ReglaNegocioException {
        Dispositivo dispositivo = dispositivoDAO.buscarPorCodigo(codigo);
        if (dispositivo == null) {
            throw new ReglaNegocioException("No existe el dispositivo con código " + codigo + ".");
        }
        if (dispositivo instanceof IGarantizable garantizable) {
            if (garantizable.tieneGarantiaExtendida()) {
                throw new ReglaNegocioException("El dispositivo " + codigo + " ya tiene la garantía extendida activada.");
            }
            garantizable.activarGarantiaExtendida();
            dispositivoDAO.actualizar(dispositivo);
        }
    }

    public void eliminarDispositivo(String codigo) throws PersistenciaException {
        dispositivoDAO.eliminar(codigo);
    }

    // Regla R2: máximo 3 dispositivos asociados por cliente
    private void validarLimiteCliente(List<Dispositivo> existentes, Cliente cliente, String codigoExcluido)
            throws ReglaNegocioException {
        long dispositivosCliente = existentes.stream()
                .filter(d -> !d.getCodigo().equals(codigoExcluido))
                .filter(d -> d.getCliente().equals(cliente))
                .count();

        if (dispositivosCliente >= MAX_DISPOSITIVOS_POR_CLIENTE) {
            throw new ReglaNegocioException("Regla R2: el cliente " + cliente.getNombre()
                    + " ya alcanzó el máximo de " + MAX_DISPOSITIVOS_POR_CLIENTE + " dispositivos asociados.");
        }
    }

    // Regla R3: máximo 5 consolas y 5 PC Gamer que no estén en estado Entregado
    private void validarCapacidadPorTipo(List<Dispositivo> existentes, TipoDispositivo tipo)
            throws ReglaNegocioException {
        long activosTipo = existentes.stream()
                .filter(d -> d.getTipo() == tipo)
                .filter(d -> d.getEstado() != EstadoReparacion.ENTREGADO)
                .count();

        int limite = switch (tipo) {
            case CONSOLA -> MAX_CONSOLAS_ACTIVAS;
            case PC_GAMER -> MAX_PC_GAMER_ACTIVOS;
        };

        if (activosTipo >= limite) {
            throw new ReglaNegocioException("Regla R3: capacidad máxima alcanzada para "
                    + tipo.getPlural() + " en taller (" + limite + " unidades no entregadas).");
        }
    }
}