1.	Introducción

Este documento resume cómo se construyó el juego "Ping Pong Extreme", desarrollado en Java con interfaz gráfica (Swing). El juego permite a dos personas jugar ping pong, con varias bolas moviéndose a la vez en pantalla, cada una manejada de forma independiente mediante hilos.
La idea principal del proyecto era ir un poco más allá del ping pong clásico: en vez de tener una sola bola, el juego puede tener varias bolas en pantalla al mismo tiempo, cada una con su propio comportamiento, y con niveles de dificultad que cambian qué tan rápido y qué tan seguido aparecen. Esto obligó a pensar bien cómo hacer que todo funcione junto sin que el programa falle o se trabe.
El trabajo se dividió entre los cuatro integrantes del grupo, cada uno encargado de una parte distinta del proyecto, para poder avanzar en paralelo y luego juntar todo en una sola aplicación.

2.	Responsabilidades del grupo

Integrante 1 se encargó de la interfaz gráfica: la ventana del juego, el área donde se dibujan las paletas y las bolas, los botones de iniciar, pausar y reiniciar, y la captura de los nombres de los jugadores al comenzar la partida.
Integrante 2 se encargó de la lógica del juego: el movimiento de las paletas, sus límites dentro de la pantalla (para que no se salgan del área de juego), y el sistema de rondas que define quién gana la partida al final.
Integrante 3 se encargó de las bolas: cada bola se mueve en su propio hilo, rebota en los bordes y en las paletas, y sale por los laterales sumando o restando puntos según su tipo. Los tipos de bola son: normal (blanca, suma 1 punto), negativa (roja, resta 2 puntos), bonus (azul, suma 2 puntos), rápida (amarilla, aumenta la velocidad), fantasma (morada, atraviesa una paleta una vez) y congelante (celeste, reduce por un momento la velocidad de la paleta rival).
Integrante 4 se encargó de la parte de concurrencia: que el juego funcione de manera segura y ordenada aunque haya muchas bolas moviéndose al mismo tiempo, además de manejar la pausa/reanudación y los puntajes de ambos jugadores.

3.	¿Cómo funciona el juego por dentro?

Cada bola corre en su propio hilo, lo que permite que todas se muevan al mismo tiempo sin bloquearse entre sí. Para que esto no cause errores, todas las bolas activas se guardan en una lista especial pensada para ser usada por varios hilos a la vez, de forma que se pueden agregar o quitar bolas mientras el juego las está dibujando en pantalla, sin que se generen fallos.
También se controla cuántas bolas pueden estar activas al mismo tiempo, según el nivel de dificultad elegido: en fácil hay pocas bolas y van lentas, mientras que en difícil o extremo aparecen más bolas, más rápido, y con más bolas especiales. Esto se maneja de forma que nunca se pasen del límite permitido, aunque se estén generando bolas nuevas todo el tiempo.
Los puntajes de ambos jugadores se manejan con un tipo de dato especial que permite sumar o restar puntos de forma segura, incluso si dos bolas anotan casi al mismo instante. Cuando termina una ronda, se compara el puntaje de ambos jugadores y se decide el ganador de forma controlada, para evitar que esto pase dos veces por error o que se cuente mal alguna ronda.
La pausa del juego se maneja de forma que, al presionar el botón de pausa, todas las bolas se "duermen" al mismo tiempo sin gastar recursos de la computadora, y al reanudar, todas despiertan y continúan su movimiento normalmente, como si nada hubiera pasado.
Por último, el efecto de la bola congelante (que reduce la velocidad de la paleta rival) se aplica de inmediato y se revierte solo, automáticamente, después de 3 segundos, sin necesidad de detener ningún otro proceso del juego mientras tanto. Esto permite que el efecto ocurra en segundo plano mientras el resto del juego sigue funcionando con normalidad.

4.	Pruebas realizadas

Durante el desarrollo se probó que varias bolas pudieran moverse al mismo tiempo en pantalla sin que el juego se trabara, se cerrara solo o mostrara errores en la consola, incluso dejando activa la mayor cantidad de bolas permitida por la dificultad más alta.
También se verificó que los puntajes se actualizaran correctamente cuando dos o más bolas anotaban casi al mismo tiempo, que el botón de pausa realmente detenía el movimiento de todas las bolas a la vez (y no solo algunas), y que al reanudar el juego todas continuaran con normalidad desde donde se quedaron.
Por último, se comprobó que la bola congelante sí reducía la velocidad de la paleta rival al tocarla, y que esa velocidad volvía a la normalidad por sí sola pasados los 3 segundos, sin necesidad de ninguna acción adicional del jugador.
