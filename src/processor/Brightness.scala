package processor

import com.sksamuel.scrimage.ImmutableImage

class Brightness(params: ujson.Obj) extends Processor {
  val factor = params.obj.get("brightness_factor")
    .map(_.num.toDouble).getOrElse(1.0)

  override def transform(img: ImmutableImage): ImmutableImage = {
    println(s"Change brightness with factor: $factor...")
    img.brightness(factor)
  }
}
