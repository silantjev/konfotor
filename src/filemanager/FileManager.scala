package filemanager

def toOsPath(filename: String, dir: os.Path = os.pwd): os.Path = {
  if filename == "~" then os.home
  else if filename.startsWith("~/") then os.home / os.RelPath(filename.drop(2))
  else if filename.startsWith("/") then os.Path(filename)
  else dir / os.RelPath(filename)
}

def findDir(dir: String): os.Path = {
  val path = toOsPath(dir, os.pwd)
  if (os.isDir(path)) path
  else throw IllegalArgumentException(s"Can not find directory \"$dir\". No directory on path \"$path\"")
}

def findFile(file: String, dir: os.Path = os.pwd): os.Path = {
  val path = toOsPath(file, dir)
  if (os.isFile(path)) path
  else throw IllegalArgumentException(s"Can not find file \"$file\". No file on path \"$path\"")
}

def readPlainText(path: os.Path): String = os.read(path)
