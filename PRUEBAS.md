# Parte A

He realizado unos pruebas cambiando los valores de N (NUMERO_PEDIDOS) y C (NUMERO_HILOS) para comprobar si se reparten bien los rangos y que el total coincida, he usado los siguientes datos:

1) N=23 y C=4
   * HILO-4 PID: 54273 con rango: 19-23 y resultado = 105 
   * HILO-3 PID: 54273 con rango: 13-18 y resultado = 93 
   * HILO-2 PID: 54273 con rango: 7-12 y resultado = 57 
   * HILO-1 PID: 54273 con rango: 1-6 y resultado = 21 
   * El total 276 es igual al resultado de la formula 276

2) N=29 y C=3
   * HILO-2 PID: 54554 con rango: 11-20 y resultado = 155 
   * HILO-3 PID: 54554 con rango: 21-29 y resultado = 225 
   * HILO-1 PID: 54554 con rango: 1-10 y resultado = 55 
   * El total 435 es igual al resultado de la formula 435

Como se puede apreciar en los resultados de las pruebas los rangos se reparten bien y el total coinciden.

# Parte B

En esta Parte no hay ningún valor que cambiar para realizar pruebas, simplemente debería de salir los estados y mensajes según el código:

```
Antes de arrancar: `NEW` 
Tras llegar a la pausa inicial: `WAITING` 
Pedido 1 del Revisor-1 
Pedido 2 del Revisor-1 
Pedido 3 del Revisor-1 
Pedido 4 del Revisor-1 
Pedido 5 del Revisor-1 
Después de reanudar: `TIMED_WAITING` 
Tras solicitar la pausa: `TIMED_WAITING` 
Después de volver a pausar: `WAITING`  
Pedido 6 del Revisor-1 
Pedido 7 del Revisor-1 
Pedido 8 del Revisor-1 
Trabajador interrumpido. 
Trabajador finalizado. 
Estado final: `TERMINATED`
```

# Parte C

Para realizar las pruebas en modo Inseguro debemos editar la configuración del arranque y poner en `Program arguments` `inseguro` y para realizar las pruebas en modo Seguro no debe de haber nada escrito en `Program arguments`, o utilizar la terminal usando los comandos citados en `README.md`.

1) Modo Inseguro resultado en consola:
   + Esperado: 2018
   + Obtenido: 1009
2) Modo Seguro resultado en consola:
   + Esperado: 2018
   + Obtenido: 2018
3) Prueba para provocar el fallo:
   * Esta prueba es para comprobar que el main lee y muestra la variable FALLO, que rellena `ContadorInseguro` cuando se produce un error. Para ello declaro la variable `private static final AtomicReference<Throwable> FALLO = new AtomicReference<>();` a nivel de clase, para que la vean tanto `ContadorInseguro` (que la rellena) como `main` (que la lee). Y para provocar el error debemos interrumpir uno de los hilos con `hilos[0].interrupt();` (que lo he dejado comentado en el código) colocándolo justo después del bucle que arranca los hilos y usar el modo `inseguro`.
   + Salida del error en consola:
     ```
     Exception in thread "main" java.lang.IllegalStateException: Fallo de la demostracion:
         at ParteC.main(ParteC.java:107)
     Caused by: java.lang.InterruptedException
         at java.base/java.util.concurrent.CyclicBarrier.dowait(CyclicBarrier.java:214)
         at java.base/java.util.concurrent.CyclicBarrier.await(CyclicBarrier.java:364)
         at ParteC$ContadorInseguro.incrementar(ParteC.java:30)
         at ParteC.lambda$main$0(ParteC.java:88)
         at java.base/java.lang.Thread.run(Thread.java:840)
      ```

