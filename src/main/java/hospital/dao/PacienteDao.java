
/*
Autor: Aaron Lopez
Fecha: 06-12-2025
Version: 1.0
Descripción: clase DAO para manejar las operaciones CRUD de Paciente
*/
package hospital.dao;

import hospital.model.Paciente;
import java.util.List;

public interface PacienteDao {
    List<Paciente> findAll() throws Exception;
    Paciente findById(Integer id) throws Exception;
    void create(Paciente p) throws Exception;
    void update(Integer id, Paciente p) throws Exception;
    void changeEstado(Integer id, boolean activo) throws Exception;

    void delete(Integer id) throws Exception;
}
