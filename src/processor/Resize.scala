package processor

import com.sksamuel.scrimage.ImmutableImage
import com.sksamuel.scrimage.ScaleMethod

class Resize(params: ujson.Obj) extends Processor {
  val width: Int = params.obj.get("width").map(_.num.toInt)
      .getOrElse(-1)
    
  val height: Int = params.obj.get("height").map(_.num.toInt)
      .getOrElse(-1)

  val factor: Double = params.obj.get("scale_factor")
    .map(_.num.toDouble).getOrElse(-1.0)

  require(
    (width > 0 || height > 0) != (factor > 0),
    "Eigher scale_factor should be set, or one of width and height, or both width and height",
    )

  val method: ScaleMethod = params.obj.get("resize_method")
    .map(parseScaleMethod).getOrElse(ScaleMethod.Bilinear)

  private def parseScaleMethod(value: ujson.Value): ScaleMethod = {
    value.str.toLowerCase match {
      case "fastscale"   => ScaleMethod.FastScale
      case "lanczos3"    => ScaleMethod.Lanczos3
      case "bspline"     => ScaleMethod.BSpline
      case "bilinear"    => ScaleMethod.Bilinear
      case "bicubic"     => ScaleMethod.Bicubic
      case "progressive" => ScaleMethod.Progressive
      case other         =>
        throw new IllegalArgumentException(s"Unknown scale method: $other")
    }
  }
    
  override def transform(img: ImmutableImage): ImmutableImage = {
    if (factor > 0) {
      println(s"Implementing resize with factor $factor by method ${method}...")
      img.scale(factor, method)
    }
    else if (width <= 0) {
      println(s"Implementing resize to height $height by method ${method}...")
      img.scaleToHeight(height, method)
    }
    else if (height <= 0) {
      println(s"Implementing resize to width $width by method ${method}...")
      img.scaleToWidth(width, method)
    }
    else {
      println(s"Implementing resize to resolution ${width}x${height} by method ${method}...")
      img.scaleTo(width, height, method)
    }
  }
}
