import common._
import scala.collection.parallel.CollectionConverters._
import Oraculo._
import ArbolSufijos._
import ReconstCadenas._
import scala.annotation.tailrec

package object ReconstCadenasPar {
  // Ingenuo paralelo
  // El espacio de busqueda se parte por la primera letra:
  // una tarea busca entre las que empiezan por 'a', otra por 'c', etc.
  // exactamente una tarea encuentra la cadena.
  def reconstruirCadenaIngenuoPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    // recibe la longitud de la secuencia que hay que reconstruir (n) y un oraculo para esa secuencia
    // y devuelve la secuencia reconstruida
    // Usa paralelismo de tareas

    // Todas las cadenas de longitud k, generadas de a una (igual que en la secuencial).
    def candidatos(k: Int): Iterator[Seq[Char]] =
      if (k == 0) Iterator(Seq())
      else for {
        c     <- alfabeto.iterator
        resto <- candidatos(k - 1)
      } yield c +: resto

    // Busca entre las cadenas de longitud n que empiezan por la letra c.
    def buscarDesde(c: Char): Option[Seq[Char]] =
      candidatos(n - 1).map(resto => c +: resto).find(o)

    val tamEspacio = math.pow(alfabeto.length, n)

    if (n <= 0) Seq()
    else if (tamEspacio <= umbral) reconstruirCadenaIngenuo(n, o)
    else {
      // Igual que el fold sobre un divisor visto en clase:
      // for (division <- split) yield task { ... }  y luego map(_.join())
      val tareas = for (c <- alfabeto) yield task { buscarDesde(c) }
      tareas.map(t => t.join()).collectFirst {
        case Some(w) => w } match {
        case Some(w) => w
        case None    => Seq()
      }
    }
  }

  // ---------------------------------------------------------------------------
  // Mejorado paralelo
  // Misma estructura que la secuencial; lo que cambia es que las preguntas al
  // oraculo de una ronda se hacen en paralelo con .par (splitter + combiner).
  // umbral: si la ronda tiene a lo sumo `umbral` candidatos, se filtra en secuencial.
  def reconstruirCadenaMejoradoPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    // recibe la longitud de la secuencia que hay que reconstruir (n), y un oraculo para esa secuencia
    // y devuelve la secuencia reconstruida
    // Usa la propiedad de que si s=s1++s2 entonces s1 y s2 tambien son subsecuencias de s
    // Usa paralelismo de tareas y/o datos

    def filtrar(cands: Vector[Seq[Char]]): Vector[Seq[Char]] =
      if (cands.length <= umbral) cands.filter(o)
      else cands.par.filter(o).toVector

    def buscar(cands: Vector[Seq[Char]]): Option[Seq[Char]] =
      if (cands.length <= umbral) cands.find(o)
      else cands.par.find(o)

    @tailrec
    def ronda(k: Int, sc: Vector[Seq[Char]]): Seq[Char] = {
      val candidatos = for {      // SC_{k-1} . Sigma
        s <- sc
        c <- alfabeto
      } yield s :+ c

      if (k == n)
        buscar(candidatos) match {
          case Some(w) => w
          case None    => Seq()
        }
      else {
        val sobreviven = filtrar(candidatos)
        if (sobreviven.isEmpty) Seq()
        else ronda(k + 1, sobreviven)
      }
    }

    if (n <= 0) Seq()
    else ronda(1, Vector(Seq()))  // SC_0 = { lambda }
  }

  // ---------------------------------------------------------------------------
  // Pendientes
  // ---------------------------------------------------------------------------
  def reconstruirCadenaTurboPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = ???

  def reconstruirCadenaTurboMejoradaPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = ???

  def reconstruirCadenaTurboAceleradaPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = ???
}