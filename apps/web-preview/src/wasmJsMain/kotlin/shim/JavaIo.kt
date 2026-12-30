package java.io
class IOException(m: String = "") : Exception(m)
class OutputStream { fun <T> use(b: (OutputStream) -> T): T = b(this); fun write(a: ByteArray) {} }
class InputStream { fun <T> use(b: (InputStream) -> T): T = b(this) }
class File(val path: String) { constructor(p: File, n: String) : this(p.path + "/" + n); fun exists() = false; val parentFile get() = this; val name = path; fun length() = 0L; fun mkdirs() = true; fun delete() = true; fun writeText(s: String) {}; fun readText() = ""; fun outputStream() = OutputStream(); fun renameTo(f: File) = true }
