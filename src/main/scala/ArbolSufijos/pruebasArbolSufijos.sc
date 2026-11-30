// =============================================================================
// Pruebas del paquete ArbolSufijos  (Persona 1 - Jorge Luis Navia López)
// =============================================================================
import ArbolSufijos._
import Oraculo._

// -----------------------------------------------------------------------------
// Trie del enunciado: árbol de sufijos de {ACAC, CACT}
// Contiene {acac, cac, ac, c, cact, act, ct, t}
// -----------------------------------------------------------------------------
val t = Nodo(' ', false, List(
  Nodo('a', false, List(
    Nodo('c', true, List(
      Nodo('a', false, List(
        Hoja('c', true)
      )),
      Hoja('t', true)
    ))
  )),
  Nodo('c', true, List(
    Nodo('a', false, List(
      Nodo('c', true, List(
        Hoja('t', true)
      ))
    )),
    Hoja('t', true)
  )),
  Hoja('t', true)
))

val vacio: Trie = Nodo(' ', false, List())

// -----------------------------------------------------------------------------
// 1. pertenece
// -----------------------------------------------------------------------------
val p1 = pertenece("ac".toList, t)                 // esperado: true  (sufijo de acac)
val p2 = pertenece("acac".toList, t)               // esperado: true  (cadena completa)
val p3 = pertenece("ca".toList, t) == false        // esperado: true  (camino existe, nodo NO marcado)
val p4 = pertenece("a".toList, t) == false         // esperado: true  (prefijo no marcado)
val p5 = pertenece("gt".toList, t) == false        // esperado: true  (no existe hijo 'g')
val p6 = pertenece(Seq[Char](), t) == false        // esperado: true  (la raíz no está marcada)
val p7 = pertenece("acact".toList, t) == false     // esperado: true  (más larga que cualquier camino)

// -----------------------------------------------------------------------------
// 2. adicionar
// -----------------------------------------------------------------------------
val a1 = adicionar("a".toList, vacio) ==
  Nodo(' ', false, List(Hoja('a', true)))                                // esperado: true

val a2 = adicionar("cat".toList, vacio) ==
  Nodo(' ', false, List(Nodo('c', false, List(Nodo('a', false, List(Hoja('t', true)))))))
                                                                         // esperado: true (rama nueva)

val a3 = adicionar("ac".toList, t) == t                                  // esperado: true (ya estaba: idempotente)

val t4 = adicionar("ag".toList, t)                                       // rama nueva bajo 'a'
val a4 = pertenece("ag".toList, t4) && !pertenece("a".toList, t4) && pertenece("acac".toList, t4)
                                                                         // esperado: true

val a5 = adicionar("tg".toList, t) ==
  Nodo(' ', false, List(t.hijos(0), t.hijos(1), Nodo('t', true, List(Hoja('g', true)))))
                                                                         // esperado: true (Hoja('t') pasa a Nodo)

val t6 = adicionar("ca".toList, t)                                       // solo marca un nodo existente
val a6 = pertenece("ca".toList, t6) && cabezas(t6) == cabezas(t)         // esperado: true

adicionar("ggg".toList, t)
val a7 = !pertenece("ggg".toList, t)                                     // esperado: true (t es inmutable)

// -----------------------------------------------------------------------------
// 3. arbolDeSufijos
// -----------------------------------------------------------------------------
val s1 = arbolDeSufijos(Seq("acac".toList, "cact".toList)) == t          // esperado: true (ejemplo del enunciado)

val s2 = arbolDeSufijos(Seq("a".toList)) ==
  Nodo(' ', false, List(Hoja('a', true)))                                // esperado: true

val s3 = arbolDeSufijos(Seq("aaaa".toList)) ==
  Nodo(' ', false, List(Nodo('a', true, List(Nodo('a', true, List(Nodo('a', true, List(Hoja('a', true)))))))))
                                                                         // esperado: true (sufijos que se solapan)

val sec = "gaatccagat".toList
val arbSec = arbolDeSufijos(Seq(sec))
val s4 = sufijos(sec).forall(x => pertenece(x, arbSec)) &&               // todos sus sufijos están
  !pertenece("gaat".toList, arbSec) &&                                   // un prefijo que no es sufijo, no
  pertenece("agat".toList, arbSec)                                       // esperado: true

// Ejemplo de la sección 2.3.4: SC2 = {AC, CA, CC}; AA no está
val arbSC2 = arbolDeSufijos(Seq("ac".toList, "ca".toList, "cc".toList))
val s5 = pertenece("ca".toList, arbSC2) && !pertenece("aa".toList, arbSC2) // esperado: true

val c1 = cabezas(arbolDeSufijos(Seq("acac".toList, "cact".toList))) == Seq('a', 'c', 't') // esperado: true

// -----------------------------------------------------------------------------
// 4. Integración con el Oráculo (así lo usará TurboAcelerada)
//    SC2 = subcadenas de longitud 2 de la secuencia oculta, guardadas en un trie
// -----------------------------------------------------------------------------
val oculta = "gaatccagat".toList
val or = crearOraculo(1)(oculta)
val sc2 = for {
  x <- alfabeto
  y <- alfabeto
  w = Seq(x, y)
  if or(w)
} yield w                                                                // aa, ag, at, ca, cc, ga, tc
val arbolSC = arbolDeSufijos(sc2)
val i1 = sc2.forall(w => pertenece(w, arbolSC))                          // esperado: true
val i2 = !pertenece("gg".toList, arbolSC)                                // esperado: true

// -----------------------------------------------------------------------------
// 5. Pruebas aleatorias de propiedades (500 casos)
//    P1: pertenece(w, arbolDeSufijos(ss)) <=> w es sufijo no vacío de algún s en ss
//    P2: pertenece(w, adicionar(x, arb))  <=> pertenece(w, arb) || w == x
// -----------------------------------------------------------------------------
val r = new scala.util.Random(2026)
def cadenaAleatoria(n: Int): Seq[Char] = (1 to n).map(_ => alfabeto(r.nextInt(4))).toList

val aleatorias = for (_ <- 1 to 500) yield {
  val ss   = (1 to 1 + r.nextInt(4)).map(_ => cadenaAleatoria(1 + r.nextInt(7)))
  val arb  = arbolDeSufijos(ss)
  val w    = cadenaAleatoria(r.nextInt(6))
  val x    = cadenaAleatoria(1 + r.nextInt(5))
  val arb2 = adicionar(x, arb)
  val prop1 = pertenece(w, arb) == (w.nonEmpty && ss.exists(s => s.endsWith(w)))
  val prop2 = pertenece(w, arb2) == (pertenece(w, arb) || w == x)
  prop1 && prop2 && pertenece(x, arb2)
}
val aleatoriasPasan = aleatorias.forall(identity)                        // esperado: true

// -----------------------------------------------------------------------------
// Resumen
// -----------------------------------------------------------------------------
val todas = Seq(p1, p2, p3, p4, p5, p6, p7, a1, a2, a3, a4, a5, a6, a7, s1, s2, s3, s4, s5, c1, i1, i2)
val todasPasan = todas.forall(identity) && aleatoriasPasan               // esperado: true
