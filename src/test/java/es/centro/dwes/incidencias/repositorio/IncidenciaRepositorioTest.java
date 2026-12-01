package es.centro.dwes.incidencias.repositorio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.centro.dwes.incidencias.modelo.Estado;
import es.centro.dwes.incidencias.modelo.Incidencia;
import es.centro.dwes.incidencias.modelo.Prioridad;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class IncidenciaRepositorioTest {

    private IncidenciaRepositorio repositorio;

    @BeforeEach
    void crearRepositorioVacio() {
        repositorio = new IncidenciaRepositorio();
    }

    private Incidencia crear(String titulo, String nombre) {
        return repositorio.crear(titulo, nombre, "usuario@empresa.es", "Software",
                Prioridad.MEDIA, "Descripción de prueba suficientemente larga.", List.of());
    }

    @Test
    @DisplayName("Las incidencias nuevas reciben identificadores correlativos y nacen abiertas")
    void crearAsignaIdentificadoresCorrelativosYEstadoAbierta() {
        Incidencia primera = crear("Fallo de red", "Marta");
        Incidencia segunda = crear("Pantalla rota", "Luis");

        assertEquals(1, primera.getId());
        assertEquals(2, segunda.getId());
        assertEquals(Estado.ABIERTA, primera.getEstado());
        assertNotNull(primera.getFechaCreacion());
    }

    @Test
    @DisplayName("buscar devuelve la incidencia guardada o vacío si no existe")
    void buscarPorIdentificador() {
        Incidencia creada = crear("Fallo de red", "Marta");

        assertTrue(repositorio.buscar(creada.getId()).isPresent());
        assertEquals("Fallo de red", repositorio.buscar(creada.getId()).orElseThrow().getTitulo());
        assertTrue(repositorio.buscar(99).isEmpty());
    }

    @Test
    @DisplayName("El listado muestra primero las incidencias más recientes")
    void listarOrdenaPorIdentificadorDescendente() {
        crear("Primera", "Ana");
        crear("Segunda", "Ana");
        crear("Tercera", "Ana");

        List<String> titulos = repositorio.listar(null, null).stream()
                .map(Incidencia::getTitulo).toList();

        assertEquals(List.of("Tercera", "Segunda", "Primera"), titulos);
    }

    @Test
    @DisplayName("El listado se puede filtrar por estado")
    void listarFiltraPorEstado() {
        Incidencia primera = crear("Fallo de red", "Marta");
        crear("Pantalla rota", "Luis");
        repositorio.actualizarEstado(primera.getId(), Estado.RESUELTA);

        assertEquals(1, repositorio.listar(null, Estado.RESUELTA).size());
        assertEquals("Fallo de red", repositorio.listar(null, Estado.RESUELTA).get(0).getTitulo());
        assertEquals(1, repositorio.listar(null, Estado.ABIERTA).size());
        assertTrue(repositorio.listar(null, Estado.EN_PROCESO).isEmpty());
    }

    @Test
    @DisplayName("El filtro de texto busca en título y solicitante sin distinguir mayúsculas")
    void listarFiltraPorTextoEnTituloOSolicitante() {
        crear("Fallo de red", "Marta");
        crear("Pantalla rota", "Luis");

        assertEquals(1, repositorio.listar("RED", null).size());
        assertEquals(1, repositorio.listar("luis", null).size());
        assertEquals(2, repositorio.listar("   ", null).size());
        assertTrue(repositorio.listar("impresora", null).isEmpty());
    }

    @Test
    @DisplayName("Cambiar el estado de una incidencia inexistente devuelve false")
    void actualizarEstadoIndicaSiExisteLaIncidencia() {
        Incidencia creada = crear("Fallo de red", "Marta");

        assertTrue(repositorio.actualizarEstado(creada.getId(), Estado.EN_PROCESO));
        assertEquals(Estado.EN_PROCESO, repositorio.buscar(creada.getId()).orElseThrow().getEstado());
        assertFalse(repositorio.actualizarEstado(99, Estado.RESUELTA));
    }

    @Test
    @DisplayName("La incidencia guarda una copia inmutable de las etiquetas")
    void lasEtiquetasSeCopianDeFormaInmutable() {
        List<String> etiquetas = new ArrayList<>(List.of("Urgente"));
        Incidencia creada = repositorio.crear("Fallo de red", "Marta", "marta@empresa.es",
                "Red", Prioridad.ALTA, "Descripción de prueba suficientemente larga.", etiquetas);

        etiquetas.add("Bloqueante");

        assertEquals(List.of("Urgente"), creada.getEtiquetas());
        assertThrows(UnsupportedOperationException.class,
                () -> creada.getEtiquetas().add("Recurrente"));
    }

    @Test
    @DisplayName("Crear incidencias desde varios hilos no repite identificadores")
    void crearEnParaleloGeneraIdentificadoresUnicos() {
        int total = 300;

        Set<Long> identificadores = IntStream.range(0, total).parallel()
                .mapToObj(i -> crear("Incidencia " + i, "Usuario").getId())
                .collect(Collectors.toSet());

        assertEquals(total, identificadores.size());
        assertEquals(total, repositorio.listar(null, null).size());
    }
}
