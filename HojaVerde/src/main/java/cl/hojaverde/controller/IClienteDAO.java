package cl.hojaverde.controller;

import cl.hojaverde.model.Client;
import java.sql.SQLException;
import java.util.List;

public interface IClienteDAO {
    void insertar(Client c) throws SQLException;

    void eliminar(String rut) throws SQLException;

    List<Client> listar() throws SQLException;
}
