package com.example.demo.security;

import com.example.demo.entity.RolEntity;
import com.example.demo.entity.UsuarioEntity;
import com.example.demo.repository.UsuarioRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private JwtAuthenticationFilter filter;

    @AfterEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void autenticaConElRolRealDeLaBaseDeDatos() throws Exception {
        when(jwtUtil.validarToken("token")).thenReturn(true);
        when(jwtUtil.obtenerUsuario("token")).thenReturn("admin");
        when(usuarioRepository.findWithRolByNombreUsuario("admin")).thenReturn(usuario("admin", "ADMIN"));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token");
        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals("admin", auth.getName());
        assertTrue(auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority())));
    }

    @Test
    void noAutenticaSiElUsuarioFueEliminado() throws Exception {
        when(jwtUtil.validarToken("token")).thenReturn(true);
        when(jwtUtil.obtenerUsuario("token")).thenReturn("eliminado");
        when(usuarioRepository.findWithRolByNombreUsuario("eliminado")).thenReturn(null);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token");
        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    private UsuarioEntity usuario(String username, String rol) {
        RolEntity r = new RolEntity();
        r.setNombreRol(rol);
        UsuarioEntity u = new UsuarioEntity();
        u.setNombreUsuario(username);
        u.setRol(r);
        return u;
    }
}
