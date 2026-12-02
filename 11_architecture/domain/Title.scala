// Value object with a SMART CONSTRUCTOR: `Title.from` is the only way to get a Title,
// and it validates. So every Title in the system is valid.
package todo.domain

opaque type Title = String

object Title:
  val MaxLength = 50

  /** Trims, then rejects empty or too-long titles. */
  def from(raw: String): Either[TodoError, Title] =
    val text = raw.trim
    if text.isEmpty then Left(TodoError.InvalidTitle("title is empty"))
    else if text.length > MaxLength then Left(TodoError.InvalidTitle(s"title is longer than $MaxLength characters"))
    else Right(text)

  extension (title: Title) def text: String = title
