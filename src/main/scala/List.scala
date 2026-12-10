sealed trait List[+A]

case object Nil extends List[Nothing]

case class Cons[+A](head: A, tail: List[A]) extends List[A]

object List {
  def apply[A](as: A*): List[A] =
    if (as.isEmpty) Nil
    else Cons(as.head, apply(as.tail*))

  def tail[A](list: List[A]): List[A] = list match {
    case Nil         => sys.error("tail of empty list")
    case Cons(_, xs) => xs
  }

  def drop[A](list: List[A], n: Int): List[A] = {
    if (n == 0) list
    else list match {
      case Cons(_, xs) => drop(xs, n - 1)
      case Nil         => Nil
    }
  }

  def dropWhile[A](list: List[A])(f: A => Boolean): List[A] =
    list match {
      case Cons(tete, queue) if f(tete) => dropWhile(queue)(f)
      case _                           => list
    }

  def setHead[A](list: List[A], nouvelleTete: A): List[A] = {
    list match {
      case Cons(_, queue) => Cons(nouvelleTete, queue)
      case Nil            => sys.error("liste vide !")
    }
  }
  def init[A](list: List[A]): List[A] = {
    list match {
      case Nil => sys.error("liste vide !")
      case Cons(_, Nil) => Nil
      case Cons(tete, queue) => Cons(tete, init(queue))
    }
  }

  def foldRight[A, B](list: List[A], z: B)(f: (A, B) => B): B = {
    list match {
      case Nil => z
      case Cons(tete, queue) => f(tete, foldRight(queue, z)(f))
    }
  }

  def length[A](l:List[A]):Int = l match {
    case Nil => 0
    case Cons(_, queue) => 1 + length(queue)
  }
  def length2[A](l:List[A]):Int = foldRight(l, 0)((_, acc) => acc + 1)


  // exercice 10
  @annotation.tailrec
  def foldLeft[A, B](list: List[A], z: B)(f: (B, A) => B): B = {
    list match {
      case Nil => z
      case Cons(tete, queue) => foldLeft(queue, f(z, tete))(f)
    }
  }

  // exercice 12
  def reverse[A](liste: List[A]): List[A] =
    foldLeft(liste, Nil: List[A])((b,a) => Cons(a, b))

  // exercice 11
  def sum(l: List[Int]): Int = foldLeft(l, 0)(_ + _)

  def product(l: List[Int]): Int = foldLeft(l, 1)(_ * _)

  def length3[A](l: List[A]): Int = foldLeft(l, 0)((acc, _) => acc + 1)


  // exercice 13
  def foldRight2[A, B](list: List[A], z: B)(f: (A, B) => B): B =
    foldLeft (reverse(list),z)((b,a) => f(a,b))


  // exercice 14 -- foldRight
  def append[A](l1: List[A], l2: List[A]): List[A] =
    foldRight(l1, l2)((a, b) => Cons(a, b))

  // exercice 14 -- foldLeft
  def append2[A](l1: List[A], l2: List[A]): List[A] =
    foldLeft(reverse(l1), l2)((b, a) => Cons(a, b))

  // exercice 15
  def flatten[A](l: List[List[A]]): List[A] =
    foldRight(l, Nil: List[A])(append)

  // exercice 16
  def add1(l: List[Int]): List[Int] =
    foldRight(l, Nil: List[Int])((a, b) => Cons(a + 1, b))

  // exercice 17
  def doubleToString(l: List[Double]): List[String] =
    foldRight(l, Nil: List[String])((a, b) => Cons(a.toString, b))

  // exercice 18
  def map[A, B](l: List[A])(f: A => B): List[B] =
    foldRight(l, Nil: List[B])((a, b) => Cons(f(a), b))

  // exercice 19
  def filter[A](l: List[A])(f: A => Boolean): List[A] =
    foldRight(l, Nil: List[A])((a, b) => if (f(a)) Cons(a, b) else b)

  // exercice 20
  def flatMap[A, B](l: List[A])(f: A => List[B]): List[B] =
    foldRight(l, Nil: List[B])((a, b) => append(f(a), b))

  // def flatMap[A, B](l: List[A])(f: A => List[B]): List[B] = flatten(map(l)(f))

  // exercice 21
  def filter2[A](l: List[A])(f: A => Boolean): List[A] =
    flatMap(l)(a => if (f(a)) Cons(a, Nil) else Nil)

}
