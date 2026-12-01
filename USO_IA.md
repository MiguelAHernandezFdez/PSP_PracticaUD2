# Uso de IA

He usado IA para algunas consultas, a continuación explico cuáles ha sido.

* Qué hacer con .idea y el .iml, que ya estaban en el primer commit, y como borrarlos del repositorio. Ya que el enunciado del ejercicio dice "excluir archivos compilados y archivos temporales del entorno."
  * Me dijo de añadirlos al `.gitignore` y usar los siguientes comandos `git rm -r --cached .idea` y `git rm --cached PSP_PracticaUD2.iml` para sacar los archivos del seguimiento y después hacer un commit de limpieza.

* ¿Como hago para sacar la variable `fallo` al main para que la pueda leer e imprimir el error?
  * Como main solo conoce la interfaz Contador, lo más limpio es añadir a la interfaz un método que devuelva el fallo (Throwable). ContadorInseguro lo implementa devolviendo fallo.get() y ContadorSeguro devolviendo null, porque no usa barrera.
  * Como lo que me propuso no lo conocía hasta ahora, simplemente hice lo que me comento el profesor por mensaje, usar una variable static final fuera de los métodos pero dentro de la clase.