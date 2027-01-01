package processor

import com.sksamuel.scrimage.ImmutableImage
import com.sksamuel.scrimage.color.GrayscaleMethod

class Grayscale(params: ujson.Obj) extends Processor {
  val method: GrayscaleMethod = params.obj.get("grayscale_method")
    .map(parseMethod).getOrElse(GrayscaleMethod.LUMA)

  private def parseMethod(value: ujson.Value) = value.str.toLowerCase match {
    case "average" => GrayscaleMethod.AVERAGE   // (R + G + B) / 3
    case "luma" => GrayscaleMethod.LUMA         // 0.2126 * R + 0.7152 * G + 0.0722 * B
    case "weighted" => GrayscaleMethod.WEIGHTED // 0.299 * R + 0.587 * G + 0.114 * B
    case other => throw new IllegalArgumentException(s"Wrong grayscale_method: $other")
  }
  override def transform(img: ImmutableImage): ImmutableImage = {
    println(s"Grayscaling by method ${method.getClass.getSimpleName }...")
    img.toGrayscale(method) 
  }
}
