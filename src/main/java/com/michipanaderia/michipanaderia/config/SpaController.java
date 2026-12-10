package com.michipanaderia.michipanaderia.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * El frontend (React con BrowserRouter) se sirve desde este mismo servicio.
 * Si el usuario recarga /productos/3, el servidor no tiene ese archivo:
 * se reenvía a index.html y React Router resuelve la ruta.
 */
@Controller
public class SpaController {

    @GetMapping({ "/productos", "/productos/{id}", "/carrito", "/login", "/registro",
            "/contactos", "/locales", "/terminos", "/admin", "/vendedor" })
    public String spa() {
        return "forward:/index.html";
    }
}
