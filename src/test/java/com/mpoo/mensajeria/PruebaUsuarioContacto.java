
package com.mpoo.mensajeria;

import com.mpoo.mensajeria.domain.Contacto;
import com.mpoo.mensajeria.domain.Usuario;
import com.mpoo.mensajeria.exception.ContactoInvalidoException;
import com.mpoo.mensajeria.repository.UsuarioRepositoryMemoria;
import com.mpoo.mensajeria.service.UsuarioContactoService;

/**
 * Prueba las operaciones del módulo de usuarios y contactos.
 *
 * @author Integrante 1
 */
public class PruebaUsuarioContacto {

    public static void main(String[] args) {

        UsuarioRepositoryMemoria repositorio =
                new UsuarioRepositoryMemoria();

        UsuarioContactoService servicio =
                new UsuarioContactoService(repositorio);

        System.out.println("=== PRUEBAS DE USUARIOS Y CONTACTOS ===");

        // 1. Registrar usuarios

        Usuario usuario1 = servicio.registrarUsuario(
                "Dante", "dante123", "5512345678"
        );

        Usuario usuario2 = servicio.registrarUsuario(
                "Alex", "alex456", "5587654321"
        );

        System.out.println("\n1. Registro de usuarios");
        System.out.println(usuario1);
        System.out.println(usuario2);

        // 2. Buscar usuarios

        System.out.println("\n2. Búsqueda de usuarios");

        Usuario encontradoPorId =
                servicio.buscarUsuarioPorId(usuario1.getId());

        Usuario encontradoPorNombre =
                servicio.buscarUsuarioPorNombreUsuario("alex456");

        verificar(
                encontradoPorId.equals(usuario1),
                "Búsqueda por ID"
        );

        verificar(
                encontradoPorNombre.equals(usuario2),
                "Búsqueda por nombre de usuario"
        );

        // 3. Agregar contacto

        System.out.println("\n3. Agregar contacto");

        servicio.agregarContacto(
                usuario1.getId(),
                usuario2.getId(),
                "Alex personal"
        );

        Contacto contacto = servicio.buscarContacto(
                usuario1.getId(),
                usuario2.getId()
        );

        verificar(
                contacto.getNombrePersonalizado().equals("Alex personal"),
                "Agregar contacto"
        );

        // 4. Editar contacto

        System.out.println("\n4. Editar contacto");

        servicio.editarContacto(
                usuario1.getId(),
                usuario2.getId(),
                "Alex"
        );

        verificar(
                contacto.getNombrePersonalizado().equals("Alex"),
                "Editar nombre personalizado"
        );

        // 5. Fijar y desfijar contacto

        System.out.println("\n5. Fijar y desfijar");

        servicio.fijarContacto(
                usuario1.getId(),
                usuario2.getId()
        );

        verificar(contacto.isFijado(), "Fijar contacto");

        servicio.desfijarContacto(
                usuario1.getId(),
                usuario2.getId()
        );

        verificar(!contacto.isFijado(), "Desfijar contacto");

        // 6. Agregar y eliminar grupos

        System.out.println("\n6. Grupos de contactos");

        servicio.agregarGrupoContacto(
                usuario1.getId(),
                usuario2.getId(),
                "Universidad"
        );

        verificar(
                contacto.getGrupos().contains("Universidad"),
                "Agregar grupo"
        );

        servicio.eliminarGrupoContacto(
                usuario1.getId(),
                usuario2.getId(),
                "Universidad"
        );

        verificar(
                !contacto.getGrupos().contains("Universidad"),
                "Eliminar grupo"
        );

        // 7. Obtener contactos

        System.out.println("\n7. Obtener contactos");

        verificar(
                servicio.obtenerContactos(usuario1.getId()).size() == 1,
                "Obtener contactos"
        );

        // 8. Comprobar que no se permitan duplicados

        System.out.println("\n8. Validación de contactos duplicados");

        try {
            servicio.agregarContacto(
                    usuario1.getId(),
                    usuario2.getId(),
                    "Otro nombre"
            );

            throw new AssertionError(
                    "Se permitió agregar un contacto duplicado."
            );

        } catch (ContactoInvalidoException e) {
            System.out.println("Correctamente rechazado: " + e.getMessage());
        }

        // 9. Comprobar que un usuario no pueda agregarse a sí mismo

        System.out.println("\n9. Validación de contacto propio");

        try {
            servicio.agregarContacto(
                    usuario1.getId(),
                    usuario1.getId(),
                    "Dante"
            );

            throw new AssertionError(
                    "Se permitió agregar al propio usuario."
            );

        } catch (ContactoInvalidoException e) {
            System.out.println("Correctamente rechazado: " + e.getMessage());
        }

        // 10. Comprobar el registro de usuarios duplicados

        System.out.println("\n10. Validación de usuarios duplicados");

        try {
            servicio.registrarUsuario(
                    "Otro Dante", "dante123", "5511111111"
            );

            throw new AssertionError(
                    "Se permitió repetir un nombre de usuario."
            );

        } catch (IllegalArgumentException e) {
            System.out.println("Correctamente rechazado: " + e.getMessage());
        }

        System.out.println("\n=== TODAS LAS PRUEBAS FINALIZARON ===");
    }

    /**
     * Comprueba si una operación produjo el resultado esperado.
     *
     * @param condicion resultado que se desea comprobar
     * @param nombre nombre de la prueba
     */
    private static void verificar(boolean condicion, String nombre) {

        if (!condicion) {
            throw new AssertionError("FALLO: " + nombre);
        }

        System.out.println("CORRECTO: " + nombre);
    }
}
