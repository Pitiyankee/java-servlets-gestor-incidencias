package es.centro.dwes.incidencias.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FormularioDatosTest {

    private static FormularioDatos conTitulo(String titulo) {
        return new FormularioDatos(titulo, "Ana Pérez", "ana@empresa.es", "Hardware",
                "ALTA", "La impresora de la planta dos no imprime.", List.of());
    }

    private static FormularioDatos conEmail(String email) {
        return new FormularioDatos("Impresora sin tinta", "Ana Pérez", email, "Hardware",
                "ALTA", "La impresora de la planta dos no imprime.", List.of());
    }

    private static FormularioDatos conDescripcion(String descripcion) {
        return new FormularioDatos("Impresora sin tinta", "Ana Pérez", "ana@empresa.es",
                "Hardware", "ALTA", descripcion, List.of());
    }

    private static FormularioDatos conEtiquetas(List<String> etiquetas) {
        return new FormularioDatos("Impresora sin tinta", "Ana Pérez", "ana@empresa.es",
                "Hardware", "ALTA", "La impresora de la planta dos no imprime.", etiquetas);
    }

    @Test
    @DisplayName("Unos datos correctos no producen errores")
    void datosValidosNoGeneranErrores() {
        FormularioDatos datos = new FormularioDatos(
                "No funciona la impresora", "Ana Pérez", "ana@empresa.es", "Hardware",
                "ALTA", "La impresora de la planta dos no imprime desde esta mañana.",
                List.of("Urgente", "Bloqueante"));

        assertTrue(datos.validar().isEmpty());
    }

    @Test
    @DisplayName("El formulario vacío falla en los campos obligatorios pero no en la prioridad por defecto")
    void formularioVacioFallaEnLosCamposObligatorios() {
        Map<String, String> errores = FormularioDatos.vacio().validar();

        assertTrue(errores.keySet().containsAll(
                List.of("titulo", "nombre", "email", "categoria", "descripcion")));
        assertFalse(errores.containsKey("prioridad"));
        assertFalse(errores.containsKey("etiquetas"));
    }

    @Test
    @DisplayName("El título admite entre 5 y 80 caracteres")
    void tituloEntreCincoYOchentaCaracteres() {
        assertTrue(conTitulo("a".repeat(4)).validar().containsKey("titulo"));
        assertFalse(conTitulo("a".repeat(5)).validar().containsKey("titulo"));
        assertFalse(conTitulo("a".repeat(80)).validar().containsKey("titulo"));
        assertTrue(conTitulo("a".repeat(81)).validar().containsKey("titulo"));
    }

    @Test
    @DisplayName("El correo debe tener formato válido y como máximo 120 caracteres")
    void correoConFormatoValido() {
        assertFalse(conEmail("ana@empresa.es").validar().containsKey("email"));
        assertTrue(conEmail("sin-arroba").validar().containsKey("email"));
        assertTrue(conEmail("ana@empresa").validar().containsKey("email"));
        assertTrue(conEmail("ana perez@empresa.es").validar().containsKey("email"));

        String largo = "a".repeat(115) + "@b.es";
        assertEquals(120, largo.length());
        assertFalse(conEmail(largo).validar().containsKey("email"));
        assertTrue(conEmail("a" + largo).validar().containsKey("email"));
    }

    @Test
    @DisplayName("Solo se aceptan las categorías y prioridades definidas")
    void categoriaYPrioridadDeLasListasPermitidas() {
        FormularioDatos categoriaNoValida = new FormularioDatos("Impresora sin tinta",
                "Ana Pérez", "ana@empresa.es", "Otra cosa", "ALTA",
                "La impresora de la planta dos no imprime.", List.of());
        FormularioDatos prioridadNoValida = new FormularioDatos("Impresora sin tinta",
                "Ana Pérez", "ana@empresa.es", "Red", "URGENTISIMA",
                "La impresora de la planta dos no imprime.", List.of());

        assertTrue(categoriaNoValida.validar().containsKey("categoria"));
        assertFalse(categoriaNoValida.validar().containsKey("prioridad"));
        assertTrue(prioridadNoValida.validar().containsKey("prioridad"));
        assertFalse(prioridadNoValida.validar().containsKey("categoria"));
    }

    @Test
    @DisplayName("La descripción admite entre 20 y 600 caracteres")
    void descripcionEntreVeinteYSeiscientosCaracteres() {
        assertTrue(conDescripcion("a".repeat(19)).validar().containsKey("descripcion"));
        assertFalse(conDescripcion("a".repeat(20)).validar().containsKey("descripcion"));
        assertFalse(conDescripcion("a".repeat(600)).validar().containsKey("descripcion"));
        assertTrue(conDescripcion("a".repeat(601)).validar().containsKey("descripcion"));
    }

    @Test
    @DisplayName("Se permiten como máximo tres etiquetas y todas de la lista")
    void maximoTresEtiquetasPermitidas() {
        assertFalse(conEtiquetas(List.of("Urgente", "Bloqueante", "Recurrente"))
                .validar().containsKey("etiquetas"));
        assertTrue(conEtiquetas(List.of("Urgente", "Bloqueante", "Recurrente",
                "Equipo compartido")).validar().containsKey("etiquetas"));
        assertTrue(conEtiquetas(List.of("Inventada")).validar().containsKey("etiquetas"));
    }

    @Test
    @DisplayName("tieneEtiqueta consulta la lista de etiquetas del formulario")
    void tieneEtiquetaConsultaLaLista() {
        FormularioDatos datos = conEtiquetas(List.of("Urgente"));

        assertTrue(datos.tieneEtiqueta("Urgente"));
        assertFalse(datos.tieneEtiqueta("Bloqueante"));
    }
}
