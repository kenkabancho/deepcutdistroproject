package com.deepcut.distro.cliente.service;

import com.deepcut.distro.cliente.dto.ClienteRequest;
import com.deepcut.distro.cliente.exception.ResourceNotFoundException;
import com.deepcut.distro.cliente.model.Cliente;
import com.deepcut.distro.cliente.repository.ClienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {
    @Mock
    private ClienteRepository repository;

    @InjectMocks
    private ClienteService service;

    @Test
    void buscarPorId_debeRetornarRegistroCuandoExiste() {
        Cliente entidad = new Cliente();
        entidad.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(entidad));

        Cliente resultado = service.buscarPorId(1L);

        assertEquals(1L, resultado.getId());
        verify(repository).findById(1L);
    }

    @Test
    void buscarPorId_debeLanzarExcepcionCuandoNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void listar_debeRetornarTodosLosClientes() {
        Cliente c1 = new Cliente();
        c1.setId(1L);
        Cliente c2 = new Cliente();
        c2.setId(2L);
        when(repository.findAll()).thenReturn(List.of(c1, c2));

        List<Cliente> resultado = service.listar();

        assertEquals(2, resultado.size());
        verify(repository).findAll();
    }

    @Test
    void crear_debeGuardarClienteConDatosDelRequest() {
        ClienteRequest request = new ClienteRequest("12345678-9", "Juan Pérez", "juan@correo.cl", "+56911111111");
        when(repository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

        Cliente resultado = service.crear(request);

        assertEquals("12345678-9", resultado.getRut());
        assertEquals("Juan Pérez", resultado.getNombre());
        assertEquals("juan@correo.cl", resultado.getEmail());
        verify(repository).save(any(Cliente.class));
    }

    @Test
    void actualizar_debeModificarClienteExistente() {
        Cliente existente = new Cliente();
        existente.setId(1L);
        existente.setRut("11111111-1");
        existente.setNombre("Nombre Viejo");
        existente.setEmail("viejo@correo.cl");
        existente.setTelefono("+56900000000");

        ClienteRequest request = new ClienteRequest("11111111-1", "Nombre Nuevo", "nuevo@correo.cl", "+56922222222");

        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

        Cliente resultado = service.actualizar(1L, request);

        assertEquals("Nombre Nuevo", resultado.getNombre());
        assertEquals("nuevo@correo.cl", resultado.getEmail());
        verify(repository).save(any(Cliente.class));
    }

    @Test
    void eliminar_debeBorrarClienteExistente() {
        Cliente existente = new Cliente();
        existente.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        service.eliminar(1L);

        verify(repository).delete(existente);
    }

    @Test
    void eliminar_debeLanzarExcepcionCuandoClienteNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.eliminar(99L));
    }
}