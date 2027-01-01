package app

import com.sksamuel.scrimage.ImmutableImage
import com.sksamuel.scrimage.nio

class FullProcess(config: Config, configDir: Option[os.Path] = None) {
  private val m_processList: List[processor.Processor] = FullProcess.parseActions(config)
  private val m_configDir: os.Path = configDir.getOrElse(os.pwd)
  private val m_inputPath: os.Path =
    filemanager.findFile(config.inputPath, m_configDir)
  private val m_outputPath: os.Path = 
    filemanager.toOsPath(config.outputPath, m_configDir)

  //Проверки
  require(
    os.isDir(m_outputPath / os.up),
    s"Output folder \"${m_outputPath / os.up}\" not found",
  )
  require(
    !os.isDir(m_outputPath),
    s"Output path \"${m_outputPath}\" is an existing directory",
  )
  if (!config.allowRewrite && os.exists(m_outputPath))
    throw new IllegalArgumentException(s"Output file \"$m_outputPath\" exists while \"allow_rewrite\" is false")
  
  //Основной метод
  def execute(): Unit = {
    //Грузим изображение из файла
    val img = ImmutableImage.loader().fromPath(m_inputPath.toNIO)
    println(s"Input: $img")

    //Обрабатываем изображение
    val result: ImmutableImage = {
      m_processList.foldLeft(img)(
        (currentImg, process) => process.transform(currentImg)
      )
    }

    //Сохраняем результат в файл
    val writer = {
      m_outputPath.ext.toLowerCase match
      case "png" if (config.outCompr >= 9) => nio.PngWriter
        .MaxCompression
      case "png" => new nio.PngWriter()
        .withCompression(config.outCompr)
      case "jpg" | "jpeg" => new nio.JpegWriter()
        .withCompression(config.outCompr)
        .withProgressive(config.outProg)
      case "gif" => new nio.GifWriter(config.outProg)
      case other => throw new IllegalArgumentException(s"Unsupported output format: $other")
    }

    os.write.over(m_outputPath, result.bytes(writer))
    println(s"Written: $m_outputPath")
  }
}

object FullProcess{
  private def parseActions(config: Config): List[processor.Processor] = {
    if (config.composition.isEmpty) List(FullProcess.parseAction(config.toAction))
    else config.composition.map(FullProcess.parseAction)
  }

  private def parseAction(config: Action): processor.Processor = {
    config.action.toLowerCase match {
      case "resize"    => processor.Resize(config.params)
      case "brightness"=> processor.Brightness(config.params)
      case "grayscale" => processor.Grayscale(config.params)
      case other       => throw new IllegalArgumentException(s"Unkown action: $other")
    }
  }
}
    // scalacv.OpenCv.load()
    // scalacv.Image.read(inputPath.toString) match {
      // case Right(img) => println(img)
      // case Left(err) => throw new IllegalArgumentException(s"не читается: $inputPath ($err)")
    // }
