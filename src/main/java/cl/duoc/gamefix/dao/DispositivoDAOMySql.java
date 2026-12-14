package cl.duoc.gamefix.dao;

import cl.duoc.gamefix.connection.ConexionBD;
import cl.duoc.gamefix.exception.PersistenciaException;
import cl.duoc.gamefix.model.Cliente;
import cl.duoc.gamefix.model.Consola;
import cl.duoc.gamefix.model.Dispositivo;
import cl.duoc.gamefix.model.EstadoReparacion;
import cl.duoc.gamefix.model.PCGamer;
import cl.duoc.gamefix.model.TipoDispositivo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

//Implementación JDBC en MySQL para la jerarquía polimórfica Dispositivo.
//Como Consola y PCGamer se guardan en una misma tabla 'dispositivo', los campos que no corresponden al tipo seleccionado se envían en NULL.
public class DispositivoDAOMySql implements DispositivoDAO {

    private static final String SQL_BASE =
            "SELECT d.codigo, d.id_tipo, d.id_estado, d.marca, d.modelo, d.anio_fabricacion, "
                    + "d.peso, d.cobertura_adicional, d.garantia_extendida, "
                    + "d.almacenamiento_gb, d.control_original, d.ram_gb, d.gpu_ram_gb, "
                    + "c.rut, c.nombre, c.telefono "
                    + "FROM dispositivo d "
                    + "INNER JOIN cliente c ON d.rut_cliente = c.rut ";

    @Override
    public List<Dispositivo> obtenerTodos() throws PersistenciaException {
        List<Dispositivo> dispositivos = new ArrayList<>();
        String sql = SQL_BASE + "ORDER BY d.codigo";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                dispositivos.add(mapearDispositivo(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener los dispositivos: " + e.getMessage(), e);
        }
        return dispositivos;
    }

    @Override
    public Dispositivo buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = SQL_BASE + "WHERE d.codigo = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearDispositivo(rs);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar el dispositivo " + codigo + ": " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public void insertar(Dispositivo dispositivo) throws PersistenciaException {
        String sql = "INSERT INTO dispositivo (codigo, id_tipo, id_estado, rut_cliente, "
                + "marca, modelo, anio_fabricacion, peso, cobertura_adicional, garantia_extendida, "
                + "almacenamiento_gb, control_original, ram_gb, gpu_ram_gb) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, dispositivo.getCodigo());
            ps.setInt(2, dispositivo.getTipo().getId());
            ps.setInt(3, dispositivo.getEstado().getId());
            ps.setString(4, dispositivo.getCliente().getRut());
            ps.setString(5, dispositivo.getMarca());
            ps.setString(6, dispositivo.getModelo());
            ps.setInt(7, dispositivo.getAnioFabricacion());
            ps.setDouble(8, dispositivo.getPeso());

            asignarColumnasEspecificas(ps, dispositivo, 9);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el dispositivo: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Dispositivo dispositivo) throws PersistenciaException {
        String sql = "UPDATE dispositivo SET id_estado = ?, rut_cliente = ?, marca = ?, modelo = ?, "
                + "anio_fabricacion = ?, peso = ?, cobertura_adicional = ?, garantia_extendida = ?, "
                + "almacenamiento_gb = ?, control_original = ?, ram_gb = ?, gpu_ram_gb = ? "
                + "WHERE codigo = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, dispositivo.getEstado().getId());
            ps.setString(2, dispositivo.getCliente().getRut());
            ps.setString(3, dispositivo.getMarca());
            ps.setString(4, dispositivo.getModelo());
            ps.setInt(5, dispositivo.getAnioFabricacion());
            ps.setDouble(6, dispositivo.getPeso());

            asignarColumnasEspecificas(ps, dispositivo, 7);
            ps.setString(13, dispositivo.getCodigo());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el dispositivo " + dispositivo.getCodigo() + " para actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el dispositivo: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM dispositivo WHERE codigo = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el dispositivo " + codigo + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el dispositivo: " + e.getMessage(), e);
        }
    }

    private Dispositivo mapearDispositivo(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("rut"),
                rs.getString("nombre"),
                rs.getString("telefono")
        );

        TipoDispositivo tipo = TipoDispositivo.desdeId(rs.getInt("id_tipo"));
        EstadoReparacion estado = EstadoReparacion.desdeId(rs.getInt("id_estado"));
        String codigo = rs.getString("codigo");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int anioFabricacion = rs.getInt("anio_fabricacion");
        double peso = rs.getDouble("peso");
        boolean coberturaAdicional = rs.getBoolean("cobertura_adicional");
        boolean garantiaExtendida = rs.getBoolean("garantia_extendida");

        Dispositivo dispositivo = switch (tipo) {
            case CONSOLA -> {
                Consola consola = new Consola(
                        codigo, marca, modelo, anioFabricacion, peso, cliente,
                        rs.getInt("almacenamiento_gb"),
                        rs.getBoolean("control_original"),
                        coberturaAdicional
                );
                consola.setGarantiaExtendida(garantiaExtendida);
                yield consola;
            }
            case PC_GAMER -> {
                PCGamer pc = new PCGamer(
                        codigo, marca, modelo, anioFabricacion, peso, cliente,
                        rs.getInt("ram_gb"),
                        rs.getInt("gpu_ram_gb"),
                        coberturaAdicional
                );
                pc.setGarantiaExtendida(garantiaExtendida);
                yield pc;
            }
        };

        dispositivo.setEstado(estado);
        return dispositivo;
    }

    private void asignarColumnasEspecificas(PreparedStatement ps, Dispositivo dispositivo, int inicio)
            throws SQLException, PersistenciaException {
        if (dispositivo instanceof Consola consola) {
            ps.setBoolean(inicio, consola.isCoberturaAdicional());
            ps.setBoolean(inicio + 1, consola.tieneGarantiaExtendida());
            ps.setInt(inicio + 2, consola.getAlmacenamientoGb());
            ps.setBoolean(inicio + 3, consola.isControlOriginal());
            ps.setNull(inicio + 4, Types.INTEGER);
            ps.setNull(inicio + 5, Types.INTEGER);
        } else if (dispositivo instanceof PCGamer pc) {
            ps.setBoolean(inicio, pc.isCoberturaAdicional());
            ps.setBoolean(inicio + 1, pc.tieneGarantiaExtendida());
            ps.setNull(inicio + 2, Types.INTEGER);
            ps.setNull(inicio + 3, Types.BOOLEAN);
            ps.setInt(inicio + 4, pc.getRamGb());
            ps.setInt(inicio + 5, pc.getGpuRamGb());
        } else {
            throw new PersistenciaException("Tipo de dispositivo no soportado.");
        }
    }
}