/*
Autor: Aaron Lopez
Fecha: 06-12-2025
Version: 1.0
Descripción: clase DAO para manejar las operaciones CRUD de Paciente
especificamente la implementación de las mismas usando JDBC
*/
package hospital.dao;

import hospital.config.DatabaseConfig;
import hospital.model.Paciente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PacienteDaoImpl implements PacienteDao {

    @Override
    public List<Paciente> findAll() throws Exception {
        List<Paciente> lista = new ArrayList<>();

        String sql = "SELECT id, nombre, apellido, correo, direccion, telefono, cedula, edad, activo " +
                "FROM pacientes";

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Paciente p = mapRowToPaciente(rs);
                lista.add(p);
            }
        }

        return lista;
    }

    @Override
    public Paciente findById(Integer id) throws Exception {
        Paciente paciente = null;

        String sql = "SELECT id, nombre, apellido, correo, direccion, telefono, cedula, edad, activo " +
                "FROM pacientes WHERE id = ?";

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    paciente = mapRowToPaciente(rs);
                }
            }
        }

        return paciente; // puede ser null si no existe
    }

    @Override
    public void create(Paciente p) throws Exception {
        String sql = "INSERT INTO pacientes " +
                "(nombre, apellido, correo, direccion, telefono, cedula, edad, activo) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, p.getNombre());
            ps.setString(2, p.getApellido());
            ps.setString(3, p.getCorreo());
            ps.setString(4, p.getDireccion());
            ps.setString(5, p.getTelefono());
            ps.setString(6, p.getCedula());
            if (p.getEdad() != null) {
                ps.setInt(7, p.getEdad());
            } else {
                ps.setNull(7, Types.INTEGER);
            }
            ps.setBoolean(8, p.getActivo() != null ? p.getActivo() : true);

            ps.executeUpdate();

            // Obtener el id generado y guardarlo en el objeto
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public void update(Integer id, Paciente p) throws Exception {
        String sql = "UPDATE pacientes SET " +
                "nombre = ?, apellido = ?, correo = ?, direccion = ?, " +
                "telefono = ?, cedula = ?, edad = ?, activo = ? " +
                "WHERE id = ?";

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getNombre());
            ps.setString(2, p.getApellido());
            ps.setString(3, p.getCorreo());
            ps.setString(4, p.getDireccion());
            ps.setString(5, p.getTelefono());
            ps.setString(6, p.getCedula());
            if (p.getEdad() != null) {
                ps.setInt(7, p.getEdad());
            } else {
                ps.setNull(7, Types.INTEGER);
            }
            ps.setBoolean(8, p.getActivo() != null ? p.getActivo() : true);

            ps.setInt(9, id);

            ps.executeUpdate();
        }
    }

    @Override
    public void changeEstado(Integer id, boolean activo) throws Exception {
        String sql = "UPDATE pacientes SET activo = ? WHERE id = ?";

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBoolean(1, activo);
            ps.setInt(2, id);

            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Integer id) throws Exception {
        String sql = "DELETE FROM pacientes WHERE id = ?";

        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);  // Establece el ID del paciente a eliminar

            int rowsAffected = ps.executeUpdate();  // Ejecuta la eliminación

            if (rowsAffected == 0) {
                throw new SQLException("No se encontró el paciente con ID: " + id);  // Si no se elimina ningún registro, lanza un error
            }
        }
    }

    // ---------------------------------------------------------
    // Método privado para no repetir código al mapear ResultSet
    // ---------------------------------------------------------
    private Paciente mapRowToPaciente(ResultSet rs) throws SQLException {
        Paciente p = new Paciente();
        p.setId(rs.getInt("id"));
        p.setNombre(rs.getString("nombre"));
        p.setApellido(rs.getString("apellido"));
        p.setCorreo(rs.getString("correo"));
        p.setDireccion(rs.getString("direccion"));
        p.setTelefono(rs.getString("telefono"));
        p.setCedula(rs.getString("cedula"));

        int edad = rs.getInt("edad");
        if (!rs.wasNull()) {
            p.setEdad(edad);
        } else {
            p.setEdad(null);
        }

        p.setActivo(rs.getBoolean("activo"));
        return p;
    }
}
