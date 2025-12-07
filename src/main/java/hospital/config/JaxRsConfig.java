/*
Autor: Aaron Lopez
Fecha: 06-12-2025
Version: 1.0
Descripción: clase de configuración para JAX-RS que nos ayuda a definir el path base de la API
*/

package hospital.config;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

@ApplicationPath("/api")
public class JaxRsConfig extends Application {
}
