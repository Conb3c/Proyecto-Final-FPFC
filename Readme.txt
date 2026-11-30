===============================================================================
 PROYECTO DE CURSO: EL PROBLEMA DE LA RECONSTRUCCIÓN DE CADENAS (PRC)
 Fundamentos de Programación Funcional y Concurrente
 Escuela de Ingeniería de Sistemas y Computación - Universidad del Valle
 Profesor: Juan Francisco Díaz Frias        Periodo: 2026-II
 Entrega: 10 de diciembre de 2026, 23:59     Sustentación: 17 de diciembre de 2026
===============================================================================

INTEGRANTES Y RESPONSABILIDADES
-------------------------------------------------------------------------------
 Persona 1  Jorge Luis Navia López  [código]   Paquete ArbolSufijos:
                                                pertenece, adicionar, arbolDeSufijos
 Persona 2  [Nombre]                [código]   reconstruirCadenaIngenuo, reconstruirCadenaMejorado
                                                y sus versiones paralelas (...Par)
 Persona 3  [Nombre]                [código]   reconstruirCadenaTurbo, reconstruirCadenaTurboMejorada
                                                y sus versiones paralelas (...Par)
 Persona 4  [Nombre]                [código]   reconstruirCadenaTurboAcelerada y
                                                reconstruirCadenaTurboAceleradaPar

Cada integrante redactó en el informe la sección correspondiente a su código.


1. CONTENIDO DEL ARCHIVO ENTREGADO
-------------------------------------------------------------------------------
 [Apellidos].zip
 |-- Readme.txt                      Este archivo.
 |-- Informe.pdf                     Informe del proyecto.
 `-- [CarpetaProyecto]/              Proyecto sbt / IntelliJ IDEA.
     |-- build.sbt                   Configuración y dependencias del proyecto (provisto).
     `-- src/main/scala/
         |-- ArbolSufijos/
         |   |-- package.scala             Trie y árboles de sufijos (Persona 1).
         |   `-- pruebasArbolSufijos.sc    Worksheet: 22 casos de prueba + 500 aleatorios.
         |-- common/
         |   `-- package.scala             Paquete provisto: task, parallel (paralelismo de tareas).
         |-- Oraculo/
         |   `-- package.scala             Paquete provisto: alfabeto, tipo Oraculo, crearOraculo.
         |-- ReconstCadenas/
         |   |-- package.scala             Versiones secuenciales (Personas 2, 3 y 4).
         |   `-- [pruebas...].sc           [Completar Personas 2, 3 y 4]
         `-- ReconstCadenasPar/
             |-- package.scala             Versiones paralelas (Personas 2, 3 y 4).
             `-- [pruebas/benchmarks].sc   [Completar: comparación con ScalaMeter]


2. DESCRIPCIÓN DE LOS PAQUETES
-------------------------------------------------------------------------------
2.1 ArbolSufijos  (src/main/scala/ArbolSufijos/package.scala)
    Define el trie inmutable:
        abstract class Trie
        case class Nodo(car: Char, marcada: Boolean, hijos: List[Trie]) extends Trie
        case class Hoja(car: Char, marcada: Boolean) extends Trie
    La raíz usa el carácter ' ' y representa la cadena vacía. Un nodo marcado indica
    que la cadena formada desde la raíz hasta él pertenece al conjunto.

    Funciones provistas por el enunciado:
      - raiz(t)            Carácter del nodo t.
      - cabezas(t)         Caracteres de los hijos de t.
    Funciones implementadas:
      - pertenece(s, t)    true si la secuencia s está en el trie t (camino completo
                           y nodo final marcado). Recursión de cola.
      - adicionar(s, t)    Nuevo trie con s agregada (t no se modifica; se reconstruye
                           solo el camino afectado).
      - arbolDeSufijos(ss) Trie con todos los sufijos no vacíos de cada secuencia de ss.
    Funciones auxiliares (públicas, reutilizables por TurboAcelerada):
      - esMarcada(t), hijosDe(t), buscarHijo(c, t), crearRama(x, xs), sufijos(s)

2.2 ReconstCadenas  (src/main/scala/ReconstCadenas/package.scala)
    [Completar Personas 2, 3 y 4: reconstruirCadenaIngenuo, reconstruirCadenaMejorado,
     reconstruirCadenaTurbo, reconstruirCadenaTurboMejorada, reconstruirCadenaTurboAcelerada]

2.3 ReconstCadenasPar  (src/main/scala/ReconstCadenasPar/package.scala)
    [Completar Personas 2, 3 y 4: versiones ...Par(umbral)(n, o), técnica de
     paralelización usada (tareas y/o datos) y uso del umbral]

2.4 common y Oraculo
    Paquetes provistos por el profesor; no se modificaron.


3. REQUISITOS
-------------------------------------------------------------------------------
 - JDK 11 o superior.
 - sbt y la versión de Scala definidas en build.sbt del proyecto provisto.
 - IntelliJ IDEA con el plugin de Scala (para ejecutar los worksheets .sc).
 - Dependencias (en build.sbt): scala-parallel-collections y ScalaMeter (benchmarks).


4. INSTRUCCIONES DE EJECUCIÓN
-------------------------------------------------------------------------------
4.1 Desde IntelliJ IDEA
    1. File > Open... y seleccionar la carpeta del proyecto (la que contiene build.sbt).
    2. Esperar a que IntelliJ importe el proyecto sbt y descargue las dependencias.
    3. Build > Build Project (o sbt compile) para compilar todos los paquetes.
    4. Abrir el worksheet deseado y ejecutarlo con el botón verde (Evaluate Worksheet):
         - src/main/scala/ArbolSufijos/pruebasArbolSufijos.sc
           Muestra el resultado de cada prueba; la última línea, todasPasan, debe ser true.
         - [Worksheets de ReconstCadenas y ReconstCadenasPar: completar]

4.2 Desde la consola con sbt
    Ubicarse en la carpeta del proyecto y ejecutar:
        sbt compile
        sbt console
    Dentro de la consola de Scala:
        scala> import ArbolSufijos._
        scala> import Oraculo._
        scala> val arbol = arbolDeSufijos(Seq("acac".toList, "cact".toList))
        scala> pertenece("cac".toList, arbol)       // true
        scala> pertenece("ca".toList, arbol)        // false
        scala> val arbol2 = adicionar("ca".toList, arbol)
        scala> pertenece("ca".toList, arbol2)       // true

    Ejemplo de reconstrucción (enunciado, sección 7):
        scala> import ReconstCadenas._
        scala> val sec = List('g','a','a','t','c','c','a','g','a','t')
        scala> val or  = crearOraculo(1)(sec)
        scala> reconstruirCadenaMejorado(sec.length, or)          // List(g, a, a, t, c, c, a, g, a, t)
        scala> val sec8 = List('g','a','a','t','c','c','a','g')   // Turbo*: n potencia de 2
        scala> reconstruirCadenaTurboAcelerada(sec8.length, crearOraculo(1)(sec8))
        [Completar con los ejemplos de las Personas 2, 3 y 4]

4.3 Benchmarks (ScalaMeter)
    [Completar: archivo, cómo se ejecuta y qué tablas produce]


5. NOTAS
-------------------------------------------------------------------------------
 - Todas las estructuras son inmutables; no se usan variables (var) ni ciclos imperativos.
 - Las funciones Turbo, TurboMejorada y TurboAcelerada suponen que n es potencia de 2.
 - El costo del oráculo se controla con el parámetro delay de crearOraculo
   (se recomienda 1 ms para las pruebas).
