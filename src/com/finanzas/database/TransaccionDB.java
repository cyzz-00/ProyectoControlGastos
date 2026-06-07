package com.finanzas.database;

import com.finanzas.models.Transaccion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TransaccionDB {

    // ==========================================
    // CONSULTAS - LECTURA DE DATOS
    // ==========================================

    /**
     * Obtiene todas las transacciones (movimientos + transferencias)
     * de un usuario, ordenadas por fecha descendente.
     */
    public static List<Transaccion> obtenerTransaccionesUsuario(int idUsuario) {
        List<Transaccion> lista = new ArrayList<>();
        String sql = "SELECT m.id_movimiento as id, m.tipo, m.monto, c.nombre_categoria as categoria, " +
                "(SELECT nombre_cuenta FROM cuentas WHERE id_cuenta = m.id_cuenta) as cuenta_origen, " +
                "NULL as cuenta_destino, m.fecha, m.descripcion as nota " +
                "FROM movimientos m LEFT JOIN categorias c ON m.id_categoria = c.id_categoria " +
                "WHERE m.id_usuario = ? " +
                "UNION ALL " +
                "SELECT t.id_transferencia as id, 'Transferencia' as tipo, t.monto, NULL as categoria, " +
                "(SELECT nombre_cuenta FROM cuentas WHERE id_cuenta = t.cuenta_origen) as cuenta_origen, " +
                "(SELECT nombre_cuenta FROM cuentas WHERE id_cuenta = t.cuenta_destino) as cuenta_destino, " +
                "t.fecha, NULL as nota " +
                "FROM transferencias t WHERE t.id_usuario = ? " +
                "ORDER BY fecha DESC";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idUsuario);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Transaccion t = new Transaccion(
                        rs.getInt("id"),
                        idUsuario,
                        rs.getString("tipo"),
                        rs.getFloat("monto"),
                        rs.getString("categoria") != null ? rs.getString("categoria") : "",
                        rs.getString("cuenta_origen"),
                        rs.getString("cuenta_destino"),
                        rs.getString("fecha"),
                        rs.getString("nota")
                );
                lista.add(t);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    /**
     * Obtiene el total de gastos agrupados por categoría en un periodo (MES O AÑO).
     */
    public static List<GastoCategoria> gastosPorCategoria(int idUsuario, String periodo) {
        String filtroFecha = "ANIO".equals(periodo)
                ? "YEAR(m.fecha) = YEAR(CURDATE())"
                : "YEAR(m.fecha) = YEAR(CURDATE()) AND MONTH(m.fecha) = MONTH(CURDATE())";

        String sql = "SELECT c.nombre_categoria as cat, COALESCE(SUM(m.monto), 0) as total " +
                "FROM movimientos m " +
                "LEFT JOIN categorias c ON m.id_categoria = c.id_categoria " +
                "WHERE m.id_usuario = ? AND LOWER(m.tipo) = 'gasto' AND " + filtroFecha + " " +
                "GROUP BY c.nombre_categoria ORDER BY total DESC";

        List<GastoCategoria> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String cat = rs.getString("cat");
                if (cat == null || cat.isEmpty()) cat = "Sin categoría";
                lista.add(new GastoCategoria(cat, rs.getDouble("total")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    /**
     * Retorna un arreglo [ingresos, gastos] totales en un periodo.
     */
    public static double[] totalesPeriodo(int idUsuario, String periodo) {
        String filtro = "ANIO".equals(periodo)
                ? "YEAR(fecha) = YEAR(CURDATE())"
                : "YEAR(fecha) = YEAR(CURDATE()) AND MONTH(fecha) = MONTH(CURDATE())";

        double ing = 0, gas = 0;
        String sql = "SELECT tipo, SUM(monto) as t FROM movimientos " +
                "WHERE id_usuario = ? AND " + filtro + " GROUP BY tipo";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String tipo = rs.getString("tipo");
                double total = rs.getDouble("t");
                if ("Ingreso".equalsIgnoreCase(tipo)) ing = total;
                else if ("Gasto".equalsIgnoreCase(tipo)) gas = total;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new double[]{ing, gas};
    }

    /**
     * Devuelve el último cambio registrado sobre una cuenta específica.
     */
    public static Float obtenerUltimoCambioPorCuenta(int idUsuario, String nombreCuenta) {
        String sql = "SELECT tipo, monto FROM (" +
                "SELECT m.tipo as tipo, m.monto as monto, m.fecha as fecha FROM movimientos m " +
                "JOIN cuentas c ON m.id_cuenta = c.id_cuenta WHERE m.id_usuario = ? AND c.nombre_cuenta = ? " +
                "UNION ALL " +
                "SELECT 'Transferencia' as tipo, t.monto as monto, t.fecha as fecha FROM transferencias t " +
                "JOIN cuentas co ON t.cuenta_origen = co.id_cuenta WHERE t.id_usuario = ? AND co.nombre_cuenta = ? " +
                "UNION ALL " +
                "SELECT 'Transferencia' as tipo, t.monto as monto, t.fecha as fecha FROM transferencias t " +
                "JOIN cuentas cd ON t.cuenta_destino = cd.id_cuenta WHERE t.id_usuario = ? AND cd.nombre_cuenta = ? " +
                ") as u ORDER BY fecha DESC LIMIT 1";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setString(2, nombreCuenta);
            ps.setInt(3, idUsuario);
            ps.setString(4, nombreCuenta);
            ps.setInt(5, idUsuario);
            ps.setString(6, nombreCuenta);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                float monto = rs.getFloat("monto");
                String tipo = rs.getString("tipo");
                return "Gasto".equalsIgnoreCase(tipo) ? -monto : monto;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ==========================================
    // OPERACIONES CRUD - CREAR, ACTUALIZAR, ELIMINAR
    // ==========================================

    /**
     * Registra una nueva transacción en la base de datos según su tipo.
     */
    public static boolean agregarTransaccion(int idUsuario, String tipo, float monto, String categoriaNombre,
                                             String cuentaOrigenNombre, String cuentaDestinoNombre, String fecha, String nota) {
        try (Connection conn = ConexionDB.getConnection()) {
            conn.setAutoCommit(false);

            Integer idCuentaOrigen = cuentaOrigenNombre != null
                    ? CuentaDB.obtenerIdCuentaPorNombre(idUsuario, extraerNombreCuenta(cuentaOrigenNombre))
                    : null;
            Integer idCuentaDestino = cuentaDestinoNombre != null
                    ? CuentaDB.obtenerIdCuentaPorNombre(idUsuario, extraerNombreCuenta(cuentaDestinoNombre))
                    : null;

            if ("Transferencia".equalsIgnoreCase(tipo)) {
                String sqlT = "INSERT INTO transferencias (id_usuario, cuenta_origen, cuenta_destino, monto, fecha) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlT)) {
                    ps.setInt(1, idUsuario);
                    ps.setObject(2, idCuentaOrigen);
                    ps.setObject(3, idCuentaDestino);
                    ps.setFloat(4, monto);
                    ps.setString(5, extraerFecha(fecha));
                    ps.executeUpdate();
                }
            } else {
                Integer idCategoria = (categoriaNombre != null && !categoriaNombre.trim().isEmpty())
                        ? obtenerIdCategoria(conn, categoriaNombre.trim(), tipo)
                        : null;

                String sqlM = "INSERT INTO movimientos (id_usuario, id_cuenta, id_categoria, tipo, monto, descripcion, fecha) VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlM)) {
                    ps.setInt(1, idUsuario);
                    ps.setObject(2, idCuentaOrigen);
                    ps.setObject(3, idCategoria);
                    ps.setString(4, tipo);
                    ps.setFloat(5, monto);
                    ps.setString(6, nota);
                    ps.setString(7, extraerFecha(fecha));
                    ps.executeUpdate();
                }
            }

            conn.commit();
            conn.setAutoCommit(true);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Elimina una transacción específica por su ID y tipo.
     */
    public static boolean eliminarTransaccion(int idTransaccion, String tipo) {
        String tabla = "Transferencia".equalsIgnoreCase(tipo) ? "transferencias" : "movimientos";
        String columna = "Transferencia".equalsIgnoreCase(tipo) ? "id_transferencia" : "id_movimiento";
        String sql = "DELETE FROM " + tabla + " WHERE " + columna + " = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTransaccion);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Actualiza una transacción existente.
     * Estrategia: elimina el registro original e inserta uno nuevo con los datos actualizados.
     */
    public static boolean actualizarTransaccion(int idUsuario, int idTransaccion, String tipoOriginal, String tipoNuevo,
                                                float montoNuevo, String categoria, String cuentaOrigen, String cuentaDestino, String fecha, String nota) {
        try (Connection conn = ConexionDB.getConnection()) {
            conn.setAutoCommit(false);

            String tablaOriginal = "Transferencia".equalsIgnoreCase(tipoOriginal) ? "transferencias" : "movimientos";
            String columnaOriginal = "Transferencia".equalsIgnoreCase(tipoOriginal) ? "id_transferencia" : "id_movimiento";
            String sqlDelete = "DELETE FROM " + tablaOriginal + " WHERE " + columnaOriginal + " = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlDelete)) {
                ps.setInt(1, idTransaccion);
                ps.executeUpdate();
            }

            Integer idCuentaOrigen = cuentaOrigen != null
                    ? CuentaDB.obtenerIdCuentaPorNombre(idUsuario, extraerNombreCuenta(cuentaOrigen))
                    : null;
            Integer idCuentaDestino = cuentaDestino != null
                    ? CuentaDB.obtenerIdCuentaPorNombre(idUsuario, extraerNombreCuenta(cuentaDestino))
                    : null;

            if ("Transferencia".equalsIgnoreCase(tipoNuevo)) {
                String sqlInsert = "INSERT INTO transferencias (id_usuario, cuenta_origen, cuenta_destino, monto, fecha) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                    ps.setInt(1, idUsuario);
                    ps.setObject(2, idCuentaOrigen);
                    ps.setObject(3, idCuentaDestino);
                    ps.setFloat(4, montoNuevo);
                    ps.setString(5, extraerFecha(fecha));
                    ps.executeUpdate();
                }
            } else {
                Integer idCategoria = (categoria != null && !categoria.trim().isEmpty())
                        ? obtenerIdCategoria(conn, categoria.trim(), tipoNuevo)
                        : null;

                String sqlInsert = "INSERT INTO movimientos (id_usuario, id_cuenta, id_categoria, tipo, monto, descripcion, fecha) VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                    ps.setInt(1, idUsuario);
                    ps.setObject(2, idCuentaOrigen);
                    ps.setObject(3, idCategoria);
                    ps.setString(4, tipoNuevo);
                    ps.setFloat(5, montoNuevo);
                    ps.setString(6, nota);
                    ps.setString(7, extraerFecha(fecha));
                    ps.executeUpdate();
                }
            }

            conn.commit();
            conn.setAutoCommit(true);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ==========================================
    // MÉTODOS AUXILIARES PRIVADOS
    // ==========================================

    private static Integer obtenerIdCategoria(Connection conn, String nombreCategoria, String tipo) throws SQLException {
        String select = "SELECT id_categoria FROM categorias WHERE nombre_categoria = ?";
        try (PreparedStatement ps = conn.prepareStatement(select)) {
            ps.setString(1, nombreCategoria);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id_categoria");
        }

        String insert = "INSERT INTO categorias (nombre_categoria, tipo) VALUES (?, ?)";
        try (PreparedStatement ps2 = conn.prepareStatement(insert, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps2.setString(1, nombreCategoria);
            ps2.setString(2, tipo != null ? tipo : "Gasto");
            ps2.executeUpdate();
            ResultSet keys = ps2.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        }
        return null;
    }

    private static String extraerNombreCuenta(String texto) {
        if (texto == null) return null;
        String[] parts = texto.split(" \\|");
        return parts.length > 0 ? parts[0].trim() : texto;
    }

    private static String extraerFecha(String fecha) {
        return fecha != null && fecha.length() >= 10 ? fecha.substring(0, 10) : fecha;
    }

    // ==========================================
    // CLASES INTERNAS
    // ==========================================

    public static class GastoCategoria {
        public String categoria;
        public double total;

        public GastoCategoria(String c, double t) {
            this.categoria = c;
            this.total = t;
        }
    }
}