object Main {

  /** Affiche OK ou ERREUR pour un test. */
  def test(nom: String, resultat: Boolean): Unit =
    if (resultat) println("OK      " + nom)
    else println("ERREUR  " + nom)

  /** Construit la file 1, 2, ..., n (pour le test des grandes files). */
  @annotation.tailrec
  def remplir(q: Queue[Int], i: Int, n: Int): Queue[Int] =
    if (i > n) q else remplir(q.enqueue(i), i + 1, n)

  def main(args: Array[String]): Unit = {

    val vide = Queue[Int]()
    val q123 = Queue[Int]().enqueue(1).enqueue(2).enqueue(3)  // Queue(List(3, 2, 1), Nil)

    // File où `in` et `out` sont toutes les deux remplies :
    // on retire 1, puis on ajoute 4 et 5 -> éléments 2, 3, 4, 5
    val mixte = q123.dequeue match {
      case Some((_, reste)) => reste.enqueue(4).enqueue(5)   // Queue(List(5, 4), List(2, 3))
      case None             => vide
    }

    println("Question 1 : l'exemple du sujet")
    test("file vide au départ", vide == Queue(Nil, Nil))
    test("enqueue 1", vide.enqueue(1) == Queue(List(1), Nil))
    test("enqueue 1, 2, 3", q123 == Queue(List(3, 2, 1), Nil))

    val etape1 = q123.dequeue
    test("1er dequeue : sort 1 et in est inversée dans out",
      etape1 == Some((1, Queue(Nil, List(2, 3)))))

    val etape2 = etape1 match {
      case Some((_, e)) => e.dequeue
      case None         => None
    }
    test("2e dequeue : sort 2", etape2 == Some((2, Queue(Nil, List(3)))))

    val etape3 = etape2 match {
      case Some((_, f)) => f.dequeue
      case None         => None
    }
    test("3e dequeue : sort 3", etape3 == Some((3, Queue(Nil, Nil))))

    val fileFinale = etape3 match {
      case Some((_, g)) => g
      case None         => q123
    }
    test("la file est vide à la fin", fileFinale.isEmpty)

    println("Question 1 : enqueue, headOption, isEmpty")
    test("isEmpty sur une file vide", vide.isEmpty)
    test("isEmpty faux sur une file non vide", !q123.isEmpty)
    test("isEmpty faux quand seule out est remplie", !Queue(Nil, List(1)).isEmpty)
    test("headOption sur une file vide", vide.headOption == None)
    test("headOption quand out est vide (in inversée)", q123.headOption == Some(1))
    test("headOption quand out est remplie", mixte.headOption == Some(2))
    test("headOption avec un seul élément", vide.enqueue(7).headOption == Some(7))
    test("headOption ne modifie pas la file", q123.headOption == Some(1) && q123 == Queue(List(3, 2, 1), Nil))
    test("enqueue quand out est remplie : ajoute dans in",
      Queue(Nil, List(1)).enqueue(2) == Queue(List(2), List(1)))
    test("immuabilité : enqueue ne modifie pas l'ancienne file",
      q123.enqueue(99).length == 4 && q123 == Queue(List(3, 2, 1), Nil))

    println("Question 2 : foldLeft")
    test("foldLeft sur une file vide renvoie la valeur de départ",
      vide.foldLeft(42)((acc, x) => acc + x) == 42)
    test("foldLeft : somme", q123.foldLeft(0)((acc, x) => acc + x) == 6)
    test("foldLeft : ordre de la tête au plus récent (in seule)",
      q123.foldLeft("")((acc, x) => acc + x) == "123")
    test("foldLeft : ordre de la tête au plus récent (in et out)",
      mixte.foldLeft("")((acc, x) => acc + x) == "2345")
    test("foldLeft : ordre quand seule out est remplie",
      Queue(Nil, List(1, 2, 3)).foldLeft("")((acc, x) => acc + x) == "123")
    test("foldLeft : la soustraction montre l'ordre gauche",
      q123.foldLeft(0)((acc, x) => acc - x) == -6)

    println("Question 3 : length, toList, filter")
    test("length d'une file vide", vide.length == 0)
    test("length de 1, 2, 3", q123.length == 3)
    test("length d'une file mixte", mixte.length == 4)
    test("toList d'une file vide", vide.toList == Nil)
    test("toList de 1, 2, 3", q123.toList == List(1, 2, 3))
    test("toList d'une file mixte", mixte.toList == List(2, 3, 4, 5))
    test("filter sur une file vide", vide.filter(x => x > 0).isEmpty)
    test("filter : garde les pairs", mixte.filter(x => x % 2 == 0).toList == List(2, 4))
    test("filter : garde tout", mixte.filter(x => true).toList == List(2, 3, 4, 5))
    test("filter : ne garde rien", mixte.filter(x => false).isEmpty)
    test("filter ne modifie pas la file d'origine",
      mixte.filter(x => x > 3).length == 2 && mixte.toList == List(2, 3, 4, 5))

    println("Question 4 : rearOption")
    test("rearOption sur une file vide", vide.rearOption == None)
    test("rearOption quand in est remplie", q123.rearOption == Some(3))
    test("rearOption quand in et out sont remplies", mixte.rearOption == Some(5))
    test("rearOption quand seule out est remplie", Queue(Nil, List(2, 3)).rearOption == Some(3))
    test("rearOption avec un seul élément", vide.enqueue(7).rearOption == Some(7))
    test("rearOption ne modifie pas la file", q123.rearOption == Some(3) && q123 == Queue(List(3, 2, 1), Nil))

    println("Question 5 : dequeue totale")
    test("dequeue sur une file vide renvoie None (plus d'erreur)", vide.dequeue == None)
    test("dequeue quand out est remplie", mixte.dequeue == Some((2, Queue(List(5, 4), List(3)))))
    test("dequeue ne modifie pas la file", q123.dequeue != None && q123 == Queue(List(3, 2, 1), Nil))

    println("Question 6 : drop")
    test("drop(0) ne retire rien", mixte.drop(0).toList == List(2, 3, 4, 5))
    test("drop d'un nombre négatif ne retire rien", mixte.drop(-3).toList == List(2, 3, 4, 5))
    test("drop(2) retire les 2 plus anciens", mixte.drop(2).toList == List(4, 5))
    test("drop(4) = taille : file vide", mixte.drop(4).isEmpty)
    test("drop(10) > taille : file vide", mixte.drop(10).isEmpty)
    test("drop sur une file vide", vide.drop(3).isEmpty)
    test("drop ne modifie pas la file d'origine", mixte.drop(2).length == 2 && mixte.length == 4)

    println("Question 7 : Autres types (fonctions polymorphiques)")
    val mots = Queue[String]().enqueue("a").enqueue("b").enqueue("c")
    test("file de String : headOption", mots.headOption == Some("a"))
    test("file de String : rearOption", mots.rearOption == Some("c"))
    test("file de String : filter", mots.filter(m => m != "b").toList == List("a", "c"))
    test("file de String : drop", mots.drop(1).toList == List("b", "c"))

    println("Grande file (récursivité terminale)")
    val grande = remplir(Queue[Int](), 1, 100000)
    test("length d'une file de 100 000 éléments", grande.length == 100000)
    test("drop(99 999) sans débordement de pile", grande.drop(99999).toList == List(100000))
    test("rearOption de la grande file", grande.rearOption == Some(100000))
  }
}
