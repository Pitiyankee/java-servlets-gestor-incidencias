package es.centro.dwes.incidencias.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EnumeracionesTest {

    @Test
    @DisplayName("Estado.desde convierte nombres válidos y devuelve null en el resto de casos")
    void estadoDesdeTexto() {
        assertEquals(Estado.ABIERTA, Estado.desde("ABIERTA"));
        assertEquals(Estado.EN_PROCESO, Estado.desde("EN_PROCESO"));
        assertEquals(Estado.RESUELTA, Estado.desde("RESUELTA"));
        assertNull(Estado.desde(null));
        assertNull(Estado.desde("   "));
        assertNull(Estado.desde("cerrada"));
    }

    @Test
    @DisplayName("Prioridad.desde convierte nombres válidos y devuelve null en el resto de casos")
    void prioridadDesdeTexto() {
        assertEquals(Prioridad.BAJA, Prioridad.desde("BAJA"));
        assertEquals(Prioridad.MEDIA, Prioridad.desde("MEDIA"));
        assertEquals(Prioridad.ALTA, Prioridad.desde("ALTA"));
        assertNull(Prioridad.desde(null));
        assertNull(Prioridad.desde("urgente"));
    }

    @Test
    @DisplayName("Cada valor tiene un texto legible para mostrar en pantalla")
    void textosLegibles() {
        assertEquals("En proceso", Estado.EN_PROCESO.getTexto());
        assertEquals("Alta", Prioridad.ALTA.getTexto());
    }
}
