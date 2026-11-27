# Mini Proyecto: Higher Order Functions en Criptografía

**Asignatura:** Programación Funcional y Reactiva
**Entrega:** Semana 8

---

## Descripción del Proyecto

Este proyecto implementa un motor de cifrado dinámico en **Scala** haciendo uso de **Funciones de Orden Superior (HOFs)**. El sistema recibe funciones de transformación como parámetros y las aplica sobre colecciones inmutables de caracteres mediante `map`. La validación de datos y la captura de excepciones se gestionan con `Try` (`Success` / `Failure`).

Se implementan dos estrategias de cifrado:

1. **Cifrado César:** desplazamiento modular sobre el alfabeto mayúsculo A-Z.
2. **Cifrado XOR:** operación lógica bit a bit con el operador `^`.

---

## Código Principal

```scala
import scala.util.{Try, Success, Failure}

// Función de orden superior: recibe la transformación f como parámetro
def procesarMensaje(msg: String, k: Int, f: (Char, Int) => Char): Try[String] = Try {
  require(msg != null && msg.nonEmpty, "El mensaje no puede estar vacio")
  msg.map(c => f(c, k))
}

// Lambda: Cifrado César (desplazamiento modular A-Z)
val cifradoCaesar: (Char, Int) => Char = (c, k) => {
  if (c < 'A' || c > 'Z')
    throw new IllegalArgumentException(s"Caracter no valido: $c")
  (((c - 'A' + k) % 26 + 26) % 26 + 'A').toChar
}

// Lambda: Cifrado XOR (operación bit a bit)
val cifradoXOR: (Char, Int) => Char = (c, k) => (c ^ k).toChar
```

<img width="976" height="519" alt="image" src="https://github.com/user-attachments/assets/b3e9dfad-a301-4a45-bab7-d0bfd2093c3b" />

**Explicación:** `procesarMensaje` valida con `require` que la cadena no sea nula ni vacía y aplica la lambda `f` a cada carácter con `map` dentro de un bloque `Try`. `cifradoCaesar` aplica el desplazamiento modular (el doble `% 26` garantiza resultados positivos con claves negativas) y `cifradoXOR` ejecuta `^` a nivel de bits.

---

## Pruebas y Resultados de Ejecución

### 1. Cifrado y Descifrado César

- **Mensaje original:** `"FUNCIONAL"` con clave $k = 3$
- **Fórmula:** $E(x, k) = (\text{pos}(x) + k) \bmod 26$

```scala
val cesarCifrado    = procesarMensaje("FUNCIONAL", 3, cifradoCaesar)
val cesarDescifrado = cesarCifrado.flatMap(txt => procesarMensaje(txt, -3, cifradoCaesar))
```

| Variable | Resultado |
| :--- | :--- |
| `cesarCifrado` | `Success("IXQFLRQDO")` |
| `cesarDescifrado` | `Success("FUNCIONAL")` |

<img width="557" height="74" alt="image" src="https://github.com/user-attachments/assets/b1db98b6-8db0-4559-8d7b-38967825b54c" />

**Explicación:** `cesarCifrado` produce `Success("IXQFLRQDO")`. Luego `cesarDescifrado` aplica la clave invertida $k = -3$ sobre el texto cifrado y recupera `"FUNCIONAL"`.

---

### 2. Cifrado y Descifrado XOR

- **Mensaje original:** `"scala"` con clave $k = 5$
- **Fórmula:** $E(x, k) = \text{ASCII}(x) \oplus k$

```scala
val xorCifrado    = procesarMensaje("scala", 5, cifradoXOR)
val xorDescifrado = xorCifrado.flatMap(txt => procesarMensaje(txt, 5, cifradoXOR))
```

**Tabla de transformación bitwise (`"scala"`, $k = 5$):**

| Carácter | ASCII | Operación XOR (`^ 5`) | Res. ASCII | Resultado |
| :---: | :---: | :---: | :---: | :---: |
| **s** | 115 | $115 \oplus 5$ | 118 | **v** |
| **c** | 99 | $99 \oplus 5$ | 102 | **f** |
| **a** | 97 | $97 \oplus 5$ | 100 | **d** |
| **l** | 108 | $108 \oplus 5$ | 105 | **i** |
| **a** | 97 | $97 \oplus 5$ | 100 | **d** |

| Variable | Resultado |
| :--- | :--- |
| `xorCifrado` | `Success("vfdid")` |
| `xorDescifrado` | `Success("scala")` |

<img width="531" height="72" alt="image" src="https://github.com/user-attachments/assets/6252b3a4-11d3-447c-a586-d467ece990c5" />

**Explicación:** al reaplicar la misma función con la misma clave sobre `"vfdid"` se recupera `"scala"`, gracias a la propiedad involutiva de XOR.

---

### 3. Manejo de Errores y Validaciones

Se incluyeron pruebas que fuerzan fallos controlados ante entradas inválidas, sin que la aplicación colapse:

```scala
val errorVacio    = procesarMensaje("", 3, cifradoCaesar)
val errorCaracter = procesarMensaje("FUNCIONAL!", 3, cifradoCaesar)
```

| Variable | Resultado |
| :--- | :--- |
| `errorVacio` | `Failure(java.lang.IllegalArgumentException: requirement failed: El mensaje no puede estar vacio)` |
| `errorCaracter` | `Failure(java.lang.IllegalArgumentException: Caracter no valido: !)` |

<img width="1292" height="77" alt="image" src="https://github.com/user-attachments/assets/dbd999ab-8628-4bda-8e69-5e86ff1d11f7" />

**Explicación:** ambas entradas generan un `Failure` con `IllegalArgumentException`, capturado por `Try` sin interrumpir la ejecución.

---

## Preguntas de Reflexión

### 1. ¿Por qué XOR es su propia inversa con el mismo operador `^`, mientras que César requiere invertir el signo de la clave?

XOR cumple la **propiedad involutiva**: $(A \oplus K) \oplus K = A \oplus (K \oplus K) = A \oplus 0 = A$. Aplicar la misma máscara de bits dos veces anula la transformación. César, en cambio, se basa en una suma modular $(p + k) \bmod 26$, así que su inversa exige una resta modular, es decir, aplicar la clave con signo opuesto $(-k)$.

### 2. ¿Qué ventajas ofrece `map` sobre un bucle `for` tradicional?

`map` promueve la **inmutabilidad**: devuelve una nueva colección sin modificar la original y sin variables mutables (`var`). Además es **declarativo**, por lo que elimina el manejo manual de índices y previene errores de límite (*off-by-one*).

### 3. ¿Cómo ayuda el tipado estático a prevenir errores al pasar funciones como argumentos?

El compilador verifica en tiempo de compilación que la función entregada a `procesarMensaje` coincida con la firma `(Char, Int) => Char`. Si los parámetros o el tipo de retorno son incompatibles, el código no compila, evitando errores de tipo en ejecución.
