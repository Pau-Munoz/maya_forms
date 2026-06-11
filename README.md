Maya Forms

Esta app la hice para el CEED (mi centro de estudios). Sirve para que los alumnos puedan rellenar formularios administrativos, por ahora el de solicitar la convalidacion de modulos de Formacion Profesional, y que les genere el PDF directamente.

Funciona en Android, en el ordenador (Windows/Mac/Linux) y en teoria tambien en iOS aunque esa parte no esta terminada.


Librerias que use y sus versiones

Kotlin 2.3.20
Kotlin Multiplatform 2.3.20, para que el mismo codigo funcione en varias plataformas
Compose Multiplatform 1.10.3, para hacer la interfaz grafica
Material3 1.10.0-alpha05, para los componentes visuales como botones y tarjetas
Ktor Client 3.1.2, para hacer peticiones a internet y descargar los JSONs
kotlinx.serialization 1.7.3, para leer y escribir JSON
kotlinx.coroutines 1.10.2, para hacer cosas en segundo plano sin que la app se congele
Apache PDFBox 3.0.1, para generar el PDF en el ordenador (en Android uso la API nativa)
Android Gradle Plugin 8.11.2
Android minSdk 24, targetSdk 36


Como esta organizado el codigo

La carpeta importante es composeApp/src/. Dentro hay tres subcarpetas principales:

commonMain es el codigo que se comparte entre todas las plataformas. Aqui esta casi todo.
androidMain es lo que es exclusivo de Android, como guardar ficheros o generar PDFs con la API de Android.
jvmMain es lo que es exclusivo del ordenador (Desktop).
iosMain tiene stubs para iOS, basicamente funciones vacias para que compile.

Dentro de commonMain hay dos bloques: data que tiene todo lo relacionado con los datos como modelos, servicios y validaciones, y ui que tiene todas las pantallas y componentes visuales.


Como funciona el patron expect/actual

Este es el concepto mas importante del proyecto. Como la app funciona en Android y en el PC, hay cosas que se hacen diferente segun la plataforma, por ejemplo donde se guardan los ficheros.

Lo que hice fue declarar la funcion o clase en commonMain con la palabra expect, y luego en androidMain y jvmMain puse la implementacion real con actual.

Por ejemplo UserService que es el que guarda los usuarios. En commonMain digo que existe un UserService con esos metodos. En androidMain guarda los datos en la carpeta interna de la app de Android. En jvmMain guarda los datos en %APPDATA%/MayaForms/ en Windows.

Lo mismo pasa con guardar y leer el JSON de estudios (AppDataService), generar el PDF (generatePdf), comprobar versiones (VersionService) y generar IDs unicos (generateId).


Como navega la app

No use ninguna libreria de navegacion, lo hice a mano con un sealed class Screen y un estado en Compose. Basicamente guardo en que pantalla estoy y la cambio cuando el usuario pulsa algo.

El flujo normal seria este:

1. La app carga y mira si hay usuarios guardados.
2. Si no hay ninguno va al formulario para crear un usuario.
3. Si hay mas de uno muestra una pantalla para elegir cual eres.
4. Si hay exactamente uno entra directamente a la pantalla de estudios.
5. Desde estudios eliges el estudio, el tipo de tramite, los subtipos y el formulario.
6. En cualquier momento puedes pulsar el icono de persona arriba para gestionar los usuarios.


Como se cargan los datos

Los datos de estudios, procedimientos y ciclos formativos vienen de GitHub. Al arrancar la app VersionService descarga un JSON con toda la info de estudios y lo guarda en el disco del usuario. Luego AppDataService lee ese JSON guardado y lo convierte en los objetos del codigo.

Los ciclos formativos como familias, cursos y modulos se descargan aparte en CourseService, directamente desde otro repositorio de GitHub, cuando el usuario llega al formulario de convalidacion.

Para las peticiones de red use Ktor con el motor OkHttp tanto en Android como en el PC.


Como se genera el PDF

Cuando el usuario rellena el formulario y pulsa Enviar, se llama a generatePdf(). Esta funcion es diferente segun la plataforma. En Android uso android.graphics.pdf.PdfDocument que es la API nativa de Android. En el PC uso Apache PDFBox.

Ambas hacen lo mismo: dibujan el texto del formulario en una hoja A4 y guardan el fichero en MayaForms/docs/ dentro de los datos de la app. La funcion devuelve la ruta del fichero creado.

El PDF incluye los datos personales del alumno, el ciclo formativo, los requisitos que marca, los modulos que quiere convalidar y la documentacion que adjunta.


Como se guardan los usuarios

Los usuarios se guardan en un fichero users.json en el disco. Es simplemente un array con los datos de cada usuario: id, nombre, apellidos, dni, email y telefono.

En Android se guarda dentro del almacenamiento privado de la app. En el PC se guarda en %APPDATA%/MayaForms/users.json.


Validaciones

Antes de guardar un usuario se comprueban los datos en Validators.kt.

El DNI/NIE comprueba que la letra de control es correcta con la formula del mod 23.
El email comprueba que tenga arroba y dominio.
El telefono comprueba que empiece por 6, 7, 8 o 9 y tenga 9 digitos.
El nombre comprueba que tenga al menos 2 caracteres.


Colores y tema

La app tiene modo oscuro y modo claro, se cambia con el boton del sol o luna de arriba a la derecha.

Modo oscuro: fondo #1A1F2E, tarjetas #242938, azul #4A9EFF.
Modo claro: fondo #F4F6FA, tarjetas blancas, azul #1A6FD4.

Ademas cada estudio tiene su propio color definido en el JSON. Ese color se usa como acento en todos los botones y elementos de ese estudio concreto.


Como ejecutarlo

En el PC con Windows: .\gradlew.bat :composeApp:run
En el PC con Mac o Linux: ./gradlew :composeApp:run
En Android: abre el proyecto en Android Studio y dale al play.

Para generar el instalador del PC: ./gradlew :composeApp:packageDistributionForCurrentOS
Esto genera un .msi en Windows, .dmg en Mac o .deb en Linux, dentro de composeApp/build/compose/binaries/.