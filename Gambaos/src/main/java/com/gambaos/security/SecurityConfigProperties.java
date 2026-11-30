package com.gambaos.security;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * Clase de configuración tipada (Type-safe Configuration Properties). Mapea
 * automáticamente las propiedades definidas bajo el prefijo "gambaos.security"
 * en los archivos YAML (application-dev.yml, application-prod.yml) directamente
 * a un objeto Java, evitando el uso de @Value dispersos y manteniendo el código
 * limpio, estructurado y desacoplado.
 */
@Configuration
@ConfigurationProperties(prefix = "gambaos.security")
@Data
public class SecurityConfigProperties {

	/**
	 * Lista de correos institucionales de los profesores autorizados, cargada de
	 * forma nativa desde la estructura de matriz del YAML. Se mantiene como
	 * 'private' siguiendo el principio de encapsulamiento para que Spring Boot
	 * inyecte los valores mediante los métodos generados por Lombok.
	 */
	private List<String> profesoresAutorizados;

}
