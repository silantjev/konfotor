package app

import upickle.implicits.key


@upickle.implicits.serializeDefaults(true)
case class Action(
  action: String,
  params: ujson.Obj = ujson.Obj(), 
) derives upickle.ReadWriter

@upickle.implicits.serializeDefaults(true)
case class Config(
  @key("input_path") inputPath: String,
  @key("output_path") outputPath: String,
  @key("allow_rewrite") allowRewrite: Boolean = false,
  @key("output_compression") outCompr: Int = 85,
  @key("output_progressive") outProg: Boolean = true,
  action: String = "",
  params: ujson.Obj = ujson.Obj(), 
  composition: List[Action] = List.empty[Action],
) derives upickle.ReadWriter {
  require(
    action.isEmpty != composition.isEmpty,
    "Wrong config: either \"action\" or \"composition\" required",
  )
  require(
    outCompr > 0 && outCompr <= 100,
    "output_compression must be in (0, 100]",
  )
  def toAction = Action(action, params)
}

