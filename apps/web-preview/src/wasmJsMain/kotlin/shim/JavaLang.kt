package java.lang
/** The preview's clock: starts at the sample time and runs in real time. */
object System { fun currentTimeMillis(): Long = preview.Demo.now(); fun nanoTime(): Long = preview.Demo.elapsed() * 1_000_000 }
