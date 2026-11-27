import scala.util.{Try, Success, Failure}

// 1 Función de Orden Superior (HOF) principal
def procesarMensaje(msg: String, clave: Int, f: (Char, Int) => Char): Try[String] =
  Try { require(msg != null && !msg.trim.isEmpty, "El mensaje no puede estar vacio")
    msg.map(c => f(c, clave)) }

// 2 Cifrado César (Desplazamiento A-Z)
val cifradoCaesar: (Char, Int) => Char = (c, k) => {
  if (c >= 'A' && c <= 'Z') {
    val pos = c.toInt - 'A'.toInt
    val nuevaPos = ((pos + k) % 26 + 26) % 26
    ('A'.toInt + nuevaPos).toChar } else {
    throw new IllegalArgumentException("Caracter no valido: " + c)
  }
}
// 3 Cifrado XOR (Bitwise ^)
val cifradoXOR: (Char, Int) => Char = (c, k) => (c.toInt ^ k).toChar

// --- PRUEBAS DEL DOCENTE ---

// Caso 1: Cifrado y descifrado César ("FUNCIONAL", k = 3)

val cesarCifrado = procesarMensaje("FUNCIONAL", 3, cifradoCaesar)
val cesarDescifrado = cesarCifrado.flatMap(txt => procesarMensaje(txt, -3, cifradoCaesar))

// Caso 2: Cifrado y descifrado XOR ("scala", k = 5)
val xorCifrado = procesarMensaje("scala", 5, cifradoXOR)
val xorDescifrado = xorCifrado.flatMap(txt => procesarMensaje(txt, 5, cifradoXOR))

// Caso 3: Manejo de errores
val errorVacio = procesarMensaje("", 3, cifradoCaesar)
val errorCaracter = procesarMensaje("FUNCIONAL!", 3, cifradoCaesar)

