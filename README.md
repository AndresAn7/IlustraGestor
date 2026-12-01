# IlustraGestor

Sistema de consola para gestionar un estudio de ilustración digital freelance: clientes,
ilustradores, encargos, entrega de versiones y facturación. Lo hice como proyecto de aula
de Programación Orientada a Objetos (Universidad de Cartagena, Ingeniería de Sistemas
nocturno, 2026-2), con la docente Taidy Johana Marrugo Simancas.

**Autor:** Andrés Felipe Anillo Capre

## Cómo se usa

Al arrancar, el programa carga `datos/estudio.csv` si existe, y al salir con la opción `0`
guarda todo. El menú permite registrar, listar, modificar y eliminar clientes e
ilustradores, crear encargos y llevarlos por su flujo (asignar ilustrador, pasar a
`EN_PROCESO`, subir versiones, marcar la final y entregar), y facturar lo entregado.
La opción 15 muestra las demostraciones de ligadura, excepciones, archivos y concurrencia.

Algunas reglas del sistema: un encargo no puede iniciar sin ilustrador ni entregarse sin una
versión final, y solo se aceptan archivos PNG, JPG, PSD y CLIP. Los encargos no se
eliminan sino que se cancelan, para no perder el historial.

## Organización del código

- `modelo`: las clases del dominio (`Persona`, `Cliente`, `ClienteEmpresa`, `Ilustrador`,
  `Encargo` y sus dos tipos, `Ilustracion`, `Factura`).
- `interfaces`: `Facturable`, `Notificable` y `Persistible`.
- `excepciones`: las tres excepciones propias.
- `servicio`: `GestorEstudio` (la lógica), `RepositorioArchivos` y las clases de facturación.
- `vista`: `MenuConsola`.

## Conceptos

- **Ligadura estática:** la sobrecarga de `Encargo.calcularPrecio()` y
  `calcularPrecio(double)`, y los métodos `presentar(Persona)` y `presentar(Cliente)` de
  `DemoLigadura`, donde el compilador elige según el tipo declarado.
- **Ligadura dinámica:** `obtenerRol()`, `calcularDescuento()` y `calcularPrecio()`
  llamados desde referencias de `Persona`, `Cliente` o `Facturable`; la versión que se
  ejecuta depende del objeto real.
- **Interfaces y herencia múltiple:** `Cliente` extiende `Persona` e implementa
  `Notificable` y `Persistible`; `Encargo` implementa `Facturable` y `Persistible`.
  `Persona` y `Encargo` siguen siendo abstractas porque tienen estado y constructores,
  mientras que las interfaces describen capacidades que pueden compartir clases sin
  relación entre sí.
- **Excepciones:** `EstadoInvalidoException` (no verificada) para operaciones que no
  corresponden al estado del objeto, `FormatoNoPermitidoException` (verificada) para
  archivos de formato incorrecto y `PersistenciaException` (verificada) para errores al
  leer o guardar. El `finally` aparece al guardar los datos al salir del menú y al cerrar
  el pool de hilos.
- **Archivos:** `RepositorioArchivos` usa `BufferedWriter` y `BufferedReader` con
  `try-with-resources`. Cada objeto se guarda en una línea de texto separada por `;`
  (método `aLinea()` de `Persistible`). Elegí CSV en lugar de JSON porque me permitía
  manejar los flujos directamente, sin librerías externas.

## Concurrencia

**Proceso que escogí:** la facturación de los clientes. Cada cliente tiene sus encargos
entregados y hay que generar una factura por cliente. Como la factura de uno no depende de
la de otro, se pueden hacer al mismo tiempo en vez de una por una. Además, en la vida real
una factura puede tardar, así que paralelizarlo ayuda.

**Tipo de concurrencia: ExecutorService.** Creé un pool de 4 hilos y le mandamos una tarea
por cada cliente. Cuando un hilo termina, agarra la siguiente tarea. Lo escogí porque,
primero, hay muchas tareas y el pool reutiliza los hilos en vez de crear uno nuevo cada
vez; segundo, cada tarea devuelve una factura, y con `Runnable` eso no se puede; y tercero,
la tabla de la clase lo recomienda para muchas tareas. Lo malo es que hay que cerrar el
pool, por eso usamos `shutdown()` en un `finally`.

**Sincronización.** Todos los hilos anotan sus facturas en `RegistroFacturacion`. Como lo
usan a la vez, sus métodos son `synchronized`; si no, se podían perder sumas o repetirse
números de factura.