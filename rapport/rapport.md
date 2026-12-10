# Rapport : une file FIFO immuable en Scala
 **AIT OUCHEGGOU Sofia** - **Programmation Fonctionnelle**
## 1. Principe

Une file FIFO fait sortir les éléments dans leur ordre d'arrivée.
La file `Queue[A](in, out)` est une *case class* (donc immuable) qui utilise deux listes du cours :

- `in` reçoit les nouveaux éléments, ajoutés devant : le plus récent est en tête ;
- `out` donne les éléments à retirer : le plus ancien est en tête.

Quand on veut retirer un élément et que `out` est vide, on retourne `in` et on la place dans `out`.

```
enqueue 1, 2, 3  →  in = (3, 2, 1)   out = ()
dequeue          →  in = ()          out = (1, 2, 3)   on retire 1
```

Chaque méthode renvoie une **nouvelle** file et ne modifie jamais l'ancienne.
Le type `A` est un paramètre : la file fonctionne avec des `Int`, des `String`, etc.

## 2. Méthodes réalisées

Seules `List.apply` et `List.foldLeft` de la liste du cours sont utilisées.
J'ai donc écrit dans l'objet compagnon `Queue` :
- `reverse`, avec `List.foldLeft` ;
- `lastOption`, par correspondance de motif.

| Question | Méthode | Fonctionnement |
|---|---|---|
| 1 | `enqueue` | ajoute l'élément devant `in` |
| 1 | `dequeue`, `headOption` | `match` sur `(in, out)` : `out` remplie, file vide, ou `out` vide (on retourne `in` puis on recommence) |
| 2 | `foldLeft` | parcourt `out`, puis `in` retournée : de la tête au plus récent |
| 3 | `length` | `foldLeft` qui ajoute 1 par élément |
| 3 | `toList` | `foldLeft` qui construit la liste à l'envers, puis `reverse` |
| 3 | `filter` | `foldLeft` qui part d'une file vide et fait `enqueue` des éléments gardés |
| 4 | `rearOption` | tête de `in`, ou dernier élément de `out` si `in` est vide |
| 6 | `drop` | appelle `dequeue` jusqu'à avoir retiré `n` éléments |

## 3. Question 5 : rendre `dequeue` totale

Au départ, `dequeue` renvoyait `(A, Queue[A])` et plantait sur une file vide (`sys.error`) :
c'était une fonction **partielle**.

Elle renvoie maintenant `Option[(A, Queue[A])]` :
- `Some((élément, nouvelle file))` si la file contient un élément ;
- `None` si elle est vide.

Elle donne donc une réponse pour toutes les files : elle est **totale**.

## 4. Question 6 : récursivité terminale

`drop` est annotée `@tailrec`. Son appel récursif `reste.drop(n - 1)` est la **dernière** opération :
il ne reste plus rien à calculer après lui, et le compilateur le transforme en boucle.
La méthode est `final` pour qu'aucune sous-classe ne puisse la redéfinir.

`foldRight` ne peut pas être annotée `@tailrec`.
Dans `f(tete, foldRight(queue, z)(f))`, il reste à appliquer `f` **après** l'appel récursif.
Les appels s'empilent donc en mémoire, et une très longue liste fait déborder la pile.

## 5. Complexités

| Méthode | `in` / `out` | Complexité |
|---|---|---|
| `headOption` | `out` non vide | O(1) |
| `headOption` | `out` vide | O(n) : il faut retourner `in` |
| `rearOption` | `in` non vide | O(1) |
| `rearOption` | `in` vide | O(n) : il faut aller au bout de `out` |

## 6. Difficultés rencontrées

- Garder le bon ordre dans `foldLeft`, car `in` est rangée à l'envers.
- Réécrire `reverse` et `lastOption`, car les autres fonctions de la liste du cours étaient interdites.
- Comparer deux files dans les tests : les mêmes éléments peuvent être répartis différemment entre `in` et `out`. J'ai donc souvent comparé avec `toList`.

## 7. Utilisation et tests

Fichiers : `src/main/scala/List.scala` (liste du cours), `Queue.scala`, `Main.scala`.

Depuis la racine du projet :

```
scala run src/main/scala
```

Le `main` affiche `OK` ou `ERREUR` pour chacun des 57 tests, et tous affichent `OK`.
Les tests vérifient chaque méthode dans les cas suivants :
- file vide, un seul élément ;
- `in` seule, `out` seule, ou les deux remplies ;
- la file d'origine ne change pas (immuabilité) ;
- une file de `String` (polymorphisme) ;
- `drop` avec 0, un nombre négatif, ou plus que la taille ;
- une file de 100 000 éléments, pour vérifier que `drop` ne fait pas déborder la pile.