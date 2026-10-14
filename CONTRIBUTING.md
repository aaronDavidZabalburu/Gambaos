# 📘 Normas de Uso de Git y GitHub en el Equipo

## 1. Restricciones sobre ramas principales

1.1. Está prohibido subir cambios directamente a la rama `main`.
1.2. Solo el gestor del proyecto puede aprobar y fusionar cambios a `main`.
1.3. La rama `main` debe mantenerse siempre estable y lista para producción.
1.4. Está prohibido subir cambios directamente a la rama `develop`.
1.5. Solo se permite fusionar cambios a `develop` mediante Pull Requests aprobados.

## 2. Creación y manejo de ramas

2.1. Todas las tareas deben desarrollarse en ramas individuales creadas desde `develop`.
2.2. Las ramas deben seguir una convención de nombres:

```
feature-TUNOMBRE/nombre-descriptivo
bugfix-TUNOMBRE/nombre-del-bug
hotfix-TUNOMBRE/arreglo-critico
```

2.3. Cada desarrollador debe trabajar únicamente en su propia rama.
2.4. Las ramas deben eliminarse después de fusionarse en `develop`.

## 3. Flujo de trabajo con Pull Requests

3.1. Todo cambio debe realizarse mediante un Pull Request dirigido a `develop`.
3.2. Cada Pull Request debe incluir una descripción clara de los cambios.
3.3. Los PR deben incluir pasos de prueba y relación con la tarea correspondiente.
3.4. Ningún PR puede fusionarse sin la aprobación de todos o del responsable técnico.
3.5. Los PR deben ser pequeños, específicos y fáciles de revisar.

## 4. Buenas prácticas de commits

4.1. Los commits deben ser frecuentes, pequeños y coherentes.
4.2. Los mensajes de commit deben seguir una estructura clara: `[feat]`, `[fix]`, `[refactor]`, `[docs]`, etc.
4.3. Está prohibido subir archivos irrelevantes (build, temporales, generados).
4.4. Es obligatorio mantener actualizado el `.gitignore`.

## 5. Pruebas y validación

5.1. Antes de hacer un PR, el desarrollador debe probar localmente su funcionalidad.
5.2. Se debe verificar que la aplicación funciona correctamente y no rompe otros módulos.
5.3. Los tests automatizados (si existen) deben pasar sin errores.

## 6. Sincronización y actualización

6.1. Es obligatorio mantener la rama de trabajo actualizada con `develop`.
6.2. Antes de crear un PR, la rama debe estar sincronizada con los últimos cambios de `develop`.

## 7. Control de calidad y estilo

7.1. Se deben seguir los estándares de código definidos por el equipo.
7.2. No se permiten commits con código comentado innecesario.
7.3. Al revisar un PR, se debe evaluar con responsabilidad y detalle.

## 8. Seguridad y control de acceso

8.1. Está prohibido subir credenciales, claves API o archivos sensibles.
8.2. La configuración sensible debe manejarse mediante `.env` y repositorios seguros.

## 9. Versionado y releases

9.1. Las versiones estables solo se generan desde `main`.
9.2. Se utilizará versionado semántico (`major.minor.patch`).
9.3. Cada release debe incluir notas de cambios en el `CHANGELOG`.

## 10. Responsabilidad y comunicación

10.1. Cualquier duda o cambio crítico debe comunicarse antes de ejecutarlo.
10.2. En caso de bloqueo, se debe avisar al equipo inmediatamente.
10.3. Se debe documentar cualquier cambio importante en el `README` o documentación interna.
