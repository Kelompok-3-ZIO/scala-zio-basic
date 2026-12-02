// A program that USES services. Its type lists exactly what it needs.
package layers

import zio.*

val program: ZIO[UserService & Database, String, Unit] =
  for
    service <- ZIO.service[UserService]                              // get the whole service
    _       <- service.register(2, "budi")
    _       <- ZIO.serviceWithZIO[UserService](_.register(3, "cici")) // or call it directly
    dup     <- service.register(1, "someone").either
    result  <- ZIO.serviceWithZIO[Database](_.query("SELECT 1"))
    _       <- ZIO.succeed(println(s"  duplicate -> $dup"))
    _       <- ZIO.succeed(println(s"  db -> $result"))
  yield ()

/** Composing layers by hand (what `.provide` does for you):
  *   a ++ b   = side by side   (provides A & B)
  *   a >>> b  = feed a into b  (b's input comes from a)
  */
val manualUserService: ULayer[UserService] =
  val notifier = NotifierConfig.layer >>> ConsoleNotifier.layer
  (InMemoryUserRepo.layer ++ notifier) >>> UserService.layer
