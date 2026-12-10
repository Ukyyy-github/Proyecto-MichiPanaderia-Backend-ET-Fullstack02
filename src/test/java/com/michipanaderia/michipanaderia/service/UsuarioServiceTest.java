package com.michipanaderia.michipanaderia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.michipanaderia.michipanaderia.DTO.UsuarioDTO;
import com.michipanaderia.michipanaderia.model.Rol;
import com.michipanaderia.michipanaderia.model.Usuario;
import com.michipanaderia.michipanaderia.repository.RolRepository;
import com.michipanaderia.michipanaderia.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private RolRepository rolRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    private Rol rolCliente;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        rolCliente = new Rol(2, "ROLE_CLIENTE");

        usuario = new Usuario();
        usuario.setId(1);
        usuario.setNombre("Ana");
        usuario.setApellido("Pérez");
        usuario.setEmail("ana@correo.cl");
        usuario.setPassword("123456");
        usuario.setRol(rolCliente);
    }

    @Test
    void guardarUsuario_encriptaLaPassword() {
        when(usuarioRepository.existsByEmail("ana@correo.cl")).thenReturn(false);
        when(rolRepository.findById(2)).thenReturn(Optional.of(rolCliente));
        when(passwordEncoder.encode("123456")).thenReturn("hash-bcrypt");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        // El cliente solo envía el id del rol; el servicio debe cargar el rol real desde la base
        usuario.setRol(new Rol(2, null));

        Usuario guardado = usuarioService.guardarUsuario(usuario);

        assertEquals("hash-bcrypt", guardado.getPassword());
        assertNotEquals("123456", guardado.getPassword());
        assertSame(rolCliente, guardado.getRol());
        assertEquals("ROLE_CLIENTE", guardado.getRol().getNombre());
        verify(passwordEncoder).encode("123456");
    }

    @Test
    void guardarUsuario_emailRepetido_lanzaExcepcionYNoGuarda() {
        when(usuarioRepository.existsByEmail("ana@correo.cl")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> usuarioService.guardarUsuario(usuario));

        assertEquals("¡Ya existe un usuario con ese email!", ex.getMessage());
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void guardarUsuario_rolInexistente_lanzaExcepcion() {
        when(usuarioRepository.existsByEmail("ana@correo.cl")).thenReturn(false);
        when(rolRepository.findById(2)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> usuarioService.guardarUsuario(usuario));

        assertEquals("¡El rol indicado no existe!", ex.getMessage());
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void buscarPorId_existente_devuelveDTOConNombreDeRol() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario));

        UsuarioDTO dto = usuarioService.buscarPorId(1);

        assertEquals("ana@correo.cl", dto.getEmail());
        assertEquals("ROLE_CLIENTE", dto.getNombreRol());
    }

    @Test
    void buscarPorId_noExiste_lanzaExcepcion() {
        when(usuarioRepository.findById(99)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> usuarioService.buscarPorId(99));

        assertEquals("¡Usuario no encontrado!", ex.getMessage());
    }
}