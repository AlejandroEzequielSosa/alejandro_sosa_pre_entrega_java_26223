# Sistema de gestión de artículos

Preentrega de Java de Talento Tech. La aplicación de consola permite ingresar, listar, consultar, modificar y eliminar artículos electrónicos y alimenticios. Cada artículo tiene un código, un nombre, un precio y una categoría del catálogo precargado.

Los artículos se guardan en un `ArrayList` en memoria durante la ejecución. Al ingresar un artículo, el menú verifica que su código sea único. El modelo valida los datos tanto al construir el objeto como al usar sus setters.

## Ejecutar en Linux

Con un JDK 8 o posterior, ejecutá estos comandos desde la raíz del repositorio.

```bash
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out com.techlab.articulo.App
```

Por ejemplo, elegí **1 - Ingresar artículo** y cargá un teclado como electrónico con código `101`, precio `1250,50`, categoría `2` (Periféricos) y garantía de `12` meses. Usá la opción **3 - Consultar un artículo** con el código `101` para ver el detalle `Garantía: 12 meses`.

## Ejecutar las pruebas

```bash
javac -encoding UTF-8 -d out $(find src test -name '*.java')
java -cp out com.techlab.articulo.PruebasPreentrega
```

Las pruebas cubren las validaciones de los modelos, las operaciones del CRUD, el rechazo de códigos duplicados, los detalles específicos de cada subtipo y la conservación del artículo si se interrumpe una modificación.

## Origen y conceptos de Java

El proyecto se desarrolló en Talento Tech tomando como referencia la consigna y la implementación de la profesora Gisel. Usa encapsulamiento, la clase abstracta `Articulo`, herencia y polimorfismo. Los dos subtipos implementan su detalle específico y reutilizan `super.toString()`.

Esta revisión incorpora las validaciones al modelo, completa la lectura antes de modificar el artículo, reutiliza la lectura de categorías y datos específicos, y agrega documentación y pruebas automatizadas sin dependencias externas.
