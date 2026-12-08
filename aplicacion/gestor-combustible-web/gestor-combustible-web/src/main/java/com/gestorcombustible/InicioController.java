
package com.gestorcombustible;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    // Atiende las solicitudes a la dirección principal /
    @GetMapping("/")
    public String inicio() {

        // Muestra el archivo templates/index.html
        return "index";
    }
}
