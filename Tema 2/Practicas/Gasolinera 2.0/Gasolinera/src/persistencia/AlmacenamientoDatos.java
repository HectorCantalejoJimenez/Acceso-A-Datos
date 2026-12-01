package persistencia;

import compatibilidad.legado.Cliente;
import compatibilidad.legado.Repostaje;

import java.util.List;

public interface AlmacenamientoDatos {
    void inicializarArchivos();
    List<Cliente> cargarClientes();
    void guardarCliente(Cliente cliente);
    List <Repostaje>cargarRepostajes();
    void guardarRepostaje(Repostaje repostaje);
    boolean existenArchivos();
    void guardarTodo(List<Cliente> c,List <Repostaje> r);
}
