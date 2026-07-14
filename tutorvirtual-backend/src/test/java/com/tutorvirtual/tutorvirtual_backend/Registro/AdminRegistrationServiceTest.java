package com.tutorvirtual.tutorvirtual_backend.Registro;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class AdminRegistrationServiceTest {

    @Test
    void falla_si_campos_estan_vacios() {

        AdminRegistrationService service =
                new AdminRegistrationService(null);

        Exception exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.register("", "", "")
        );

        assertEquals("Campos vacíos", exception.getMessage());
    }

    @Test
void falla_si_correo_no_es_valido() {

    AdminRegistrationService service =
            new AdminRegistrationService(null);

    Exception exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.register("correo_invalido", "Admin123", "Admin123")
    );

    assertEquals("Correo electronico invalido", exception.getMessage());
}

@Test
void falla_si_contrasenas_no_coinciden() {

    AdminRegistrationService service =
            new AdminRegistrationService(null);

    Exception exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.register(
                    "231200@unamba.edu.pe",
                    "Admin123",
                    "Admin321"
            )
    );

    assertEquals("La contraseña no coincide", exception.getMessage());
}

@Test
void falla_si_correo_ya_existe() {

    AdminRepository repo = mock(AdminRepository.class);
    when(repo.existsByEmail("231200@unamba.edu.pe")).thenReturn(true);

    AdminRegistrationService service =
            new AdminRegistrationService(repo);

    Exception exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.register(
                    "231200@unamba.edu.pe",
                    "Admin123",
                    "Admin123"
            )
    );

    assertEquals("Correo electrónico ya registrado", exception.getMessage());
}



}