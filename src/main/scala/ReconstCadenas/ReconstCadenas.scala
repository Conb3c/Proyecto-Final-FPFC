/****
Universidad del Valle
Ingeniería de Sistemas
Programación Funcional
Taller 3

Autores : JUAN DAVID SOLARTE CHAMORRO

******/
import ArbolSufijos._
import Oraculo._
import scala.annotation.tailrec

package object ReconstCadenas {


  // 3.1 Solucion ingenua
  // Recorre todas las cadenas de longitud n sobre el alfabeto, en orden
  // y devuelve la primera que el oraculo acepta.
  // Como el candidato mide lo mismo que la cadena secreta, "ser subcadena"
  // equivale a "ser igual", asi que la primera aceptada es la respuesta.
  def reconstruirCadenaIngenuo(n: Int, o: Oraculo): Seq[Char] = {

    // Todas las cadenas de longitud k, generadas de a una:
    // son 4^k, y guardarlas todas en una lista no cabe en memoria para k grande.
    def candidatos(k: Int): Iterator[Seq[Char]] =
      if (k == 0) Iterator(Seq())
      else for {
        c     <- alfabeto.iterator
        resto <- candidatos(k - 1)
      } yield c +: resto

    // find se detiene en la primera que cumple: no genera las demas.
    candidatos(n).find(o) match {
      case Some(w) => w
      case None    => Seq()
    }
  }


  // Solucion mejorada 
  // Propiedad: si s = s1 ++ s2 es subcadena de S, s1 y s2 tambien lo son.
  // Por eso basta extender de a una letra SOLO los candidatos que el oraculo
  // confirmo en la ronda anterior.
  def reconstruirCadenaMejorado(n: Int, o: Oraculo): Seq[Char] = {

    // sc = SC_{k-1}: candidatos de longitud k-1 que son subcadenas de S.
    @tailrec
    def ronda(k: Int, sc: Vector[Seq[Char]]): Seq[Char] = {
      // SC_k <- SC_{k-1}
      val candidatos = for {
        s <- sc
        c <- alfabeto
      } yield s :+ c

      if (k == n)
        // Ultima ronda: se pregunta hasta encontrar la de longitud n 
        candidatos.find(o) match {
          case Some(w) => w
          case None    => Seq()
        }
      else {
        // Se quitan los que el oraculo rechaza 
        val sobreviven = candidatos.filter(o)
        if (sobreviven.isEmpty) Seq()
        else ronda(k + 1, sobreviven)
      }
    }

    if (n <= 0) Seq()
    else ronda(1, Vector(Seq()))   // SC_0 = { lambda }
  }

  // ---------------------------------------------------------------------------
  // Pendientes (Avance y falta de comentarios para la documentacion)
  // ---------------------------------------------------------------------------
  def reconstruirCadenaTurbo(n: Int, o: Oraculo): Seq[Char] = ???
  @tailrec
    def avanzar(sc: Seq[Seq[Char]], kActual: Int): Seq[Char] = {
      if (kActual > n) {
        sc.find(_.length == n).getOrElse(Seq.empty)
      } else {
        val candidatas = for {
          s1 <- sc
          s2 <- sc
        } yield s1 ++ s2

        val validas = candidatas.filter(o)
        avanzar(validas, kActual * 2)
      }
    }

    val iniciales = alfabeto.map(c => Seq(c)).filter(o)
    if (n <= 0) Seq.empty
    else if (n == 1) iniciales.headOption.getOrElse(Seq.empty)
    else avanzar(iniciales, 2)
  }
  def reconstruirCadenaTurboMejorada(n: Int, o: Oraculo): Seq[Char] = ???
  def subcadenasDeLongitudK(s: Seq[Char], k: Int): Seq[Seq[Char]] =
      if (k <= 0 || s.length < k) Seq.empty
      else (0 to s.length - k).map(i => s.slice(i, i + k))

    def pasaFiltro(candidata: Seq[Char], scPrevio: Seq[Seq[Char]], kSub: Int): Boolean = {
      val subcadenas = subcadenasDeLongitudK(candidata, kSub)
      subcadenas.forall(sub => scPrevio.contains(sub))
    }

    @tailrec
    def avanzar(sc: Seq[Seq[Char]], kActual: Int): Seq[Char] = {
      if (kActual > n) {
        sc.find(_.length == n).getOrElse(Seq.empty)
      } else {
        val kMitad = kActual / 2
        val candidatas = for {
          s1 <- sc
          s2 <- sc
          cand = s1 ++ s2
          if pasaFiltro(cand, sc, kMitad)
        } yield cand

        val validas = candidatas.filter(o)
        avanzar(validas, kActual * 2)
      }
    }

    val iniciales = alfabeto.map(c => Seq(c)).filter(o)
    if (n <= 0) Seq.empty
    else if (n == 1) iniciales.headOption.getOrElse(Seq.empty)
    else avanzar(iniciales, 2)
  }
}
  def reconstruirCadenaTurboAcelerada(n: Int, o: Oraculo): Seq[Char] = ???
}
