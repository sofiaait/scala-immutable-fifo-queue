/** Une file FIFO immuable, faite de deux listes du cours.
  * - `in`  reçoit les éléments ajoutés (le plus récent est en tête de `in`).
  * - `out` donne les éléments à retirer (le plus ancien est en tête de `out`).
  */
case class Queue[A](in: List[A] = Nil, out: List[A] = Nil) {

  // ---------------------------------------------------------------
  // Question 1
  // ---------------------------------------------------------------

  /** Ajoute l'élément `x` en fin de file. O(1). */
  def enqueue(x: A): Queue[A] = Queue(Cons(x, in), out)

  /** Retire la tête de la file (l'élément le plus ancien).
    * Question 5 : version totale. Elle renvoie None si la file est vide,
    * au lieu de planter comme la version partielle de la question 1.
    */
  def dequeue: Option[(A, Queue[A])] = (in, out) match {
    case (_, Cons(tete, reste)) => Some((tete, Queue(in, reste)))
    case (Nil, Nil)             => None
    case (_, Nil)               => Queue(Nil, Queue.reverse(in)).dequeue
  }

  /** La tête de la file (l'élément le plus ancien), si elle existe.
    * O(1) si `out` n'est pas vide, O(n) sinon (il faut inverser `in`).
    */
  def headOption: Option[A] = (in, out) match {
    case (_, Cons(tete, _)) => Some(tete)
    case (Nil, Nil)         => None
    case (_, Nil)           => Queue(Nil, Queue.reverse(in)).headOption
  }

  /** Vrai si la file est vide. */
  def isEmpty: Boolean = in == Nil && out == Nil

  // ---------------------------------------------------------------
  // Question 2
  // ---------------------------------------------------------------

  /** Parcourt les éléments de la tête (le plus ancien) au plus récent.
    * On parcourt d'abord `out` (déjà dans le bon ordre),
    * puis `in` inversée (car le plus récent est en tête de `in`).
    */
  def foldLeft[B](z: B)(f: (B, A) => B): B = {
    val apresOut = List.foldLeft(out, z)(f)
    List.foldLeft(Queue.reverse(in), apresOut)(f)
  }

  // ---------------------------------------------------------------
  // Question 3
  // ---------------------------------------------------------------

  /** Le nombre d'éléments de la file. */
  def length: Int = foldLeft(0)((acc, _) => acc + 1)

  /** Les éléments dans une liste, de la tête au plus récent.
    * Le foldLeft construit la liste à l'envers (Cons ajoute devant),
    * on la remet donc à l'endroit avec reverse.
    */
  def toList: List[A] = {
    val aLEnvers = foldLeft(Nil: List[A])((acc, x) => Cons(x, acc))
    Queue.reverse(aLEnvers)
  }

  /** Garde seulement les éléments qui vérifient `p`, dans le même ordre. */
  def filter(p: A => Boolean): Queue[A] =
    foldLeft(Queue[A]())((acc, x) => if (p(x)) acc.enqueue(x) else acc)

  // ---------------------------------------------------------------
  // Question 4
  // ---------------------------------------------------------------

  /** Le dernier élément de la file (le plus récent), sans modifier la file.
    * O(1) si `in` n'est pas vide, O(n) sinon (dernier élément de `out`).
    */
  def rearOption: Option[A] = (in, out) match {
    case (Cons(tete, _), _) => Some(tete)
    case (Nil, Nil)         => None
    case (Nil, _)           => Queue.lastOption(out)
  }

  // ---------------------------------------------------------------
  // Question 6
  // ---------------------------------------------------------------

  /** Retire les `n` premiers éléments (tous s'il y en a moins de `n`). */
  @annotation.tailrec
  final def drop(n: Int): Queue[A] =
    if (n <= 0) this
    else dequeue match {
      case None              => this
      case Some((_, reste))  => reste.drop(n - 1)
    }
}

object Queue {

  /** Inverse une liste, avec le foldLeft de la liste du cours. O(n). */
  def reverse[A](liste: List[A]): List[A] =
    List.foldLeft(liste, Nil: List[A])((acc, x) => Cons(x, acc))

  /** Le dernier élément d'une liste, s'il existe. O(n). */
  @annotation.tailrec
  def lastOption[A](liste: List[A]): Option[A] = liste match {
    case Nil              => None
    case Cons(x, Nil)     => Some(x)
    case Cons(_, reste)   => lastOption(reste)
  }
}
