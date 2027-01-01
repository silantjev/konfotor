package processor

import com.sksamuel.scrimage.ImmutableImage

abstract class Processor {
  def transform(img: ImmutableImage): ImmutableImage
}
