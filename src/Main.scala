package app

object Exit:
  val Ok        = 0
  val Other     = 1
  val Usage     = 2   // неверные аргументы CLI
  val Config    = 3   // парсинг/валидация конфига
  val Io        = 4   // файловые ошибки

@main def run(args: String*): Unit = {
  try {
    val path: os.Path = args.length match {
      case 0 => filemanager.findFile("data/config.json", os.Path(sourcecode.File()) / os.up / os.up)
      case 1 => filemanager.findFile(args.head, os.pwd)
      case _ => println("Needed only 1 argument. By default data/config.json"); sys.exit(Exit.Usage)
    }
    val jsonStr = filemanager.readPlainText(path)

    val config = upickle.read[Config](jsonStr)

    val fullProc = new FullProcess(config, Some(path / os.up))

    fullProc.execute()
  }
  catch {
    case e: IllegalArgumentException =>
      println(s"Config Error: ${e.getMessage}"); sys.exit(Exit.Config)
    case e: upickle.core.AbortException =>
      println(s"JSON Error: ${e.getMessage}"); sys.exit(Exit.Config)
    case e: java.io.IOException =>
      println(s"IO Error: ${e.getMessage}"); sys.exit(Exit.Io)
    case e: Exception  =>
      println(s"Error: ${e.getMessage}") ; sys.exit(Exit.Other)
  }
}
