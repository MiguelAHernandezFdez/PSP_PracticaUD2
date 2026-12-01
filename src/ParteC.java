import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.atomic.AtomicReference;

public class ParteC {
    private static final int REPETICIONES = 1009; // 1000 + P (Dato sacado del README.md)
    private static final int NUM_HILOS = 2;
    // Guardan el primer fallo que ocurra
    private static final AtomicReference<Throwable> FALLO = new AtomicReference<>();

    // Operaciones que deben tener ambos contadores
    interface Contador {
        void incrementar();
        int leer();
    }

    // Metodo Inseguro SIN synchronized
    static class ContadorInseguro implements Contador{
        // Variable compartida para los dos hilos, declaro la variable volatile para comprobar que se siguen
        // perdiendo actualizaciones
        volatile int valor = 0;
        // La barrera necesita la cantidad de numero de hilos
        CyclicBarrier barrera = new CyclicBarrier(NUM_HILOS);

        @Override
        public void incrementar() {
            try {
                int copia = valor;
                // Ninguno escribe hasta que ambos hayan leido
                barrera.await();

                // Ambos escriben el valor
                valor = copia + 1;

                // Ninguno inicia la siguiente ronda hasta que no hayan escrito
                barrera.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();

                // Registro el fallo solo si todavia no hay otro
                FALLO.compareAndSet(null, e);
            } catch (BrokenBarrierException e) {
                // La barrera ya no se puede completar en esta fase
                FALLO.compareAndSet(null, e);
            }
        }

        @Override
        public int leer() {
            return valor;
        }
    }

    // Metodo Seguro CON synchronized
    static class ContadorSeguro implements Contador{
        // Variable compartida para los dos hilos
        private int valor = 0;
        @Override
        public synchronized void incrementar() {
            valor++;
        }

        @Override
        public synchronized int leer() {
            return valor;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Contador contador;

        String modo = args.length == 0 ? "seguro" : args[0];

        // Si no nos indica un modo se utiliza el modo seguro por defecto
        if (modo.equals("inseguro")){
            contador = new ContadorInseguro();
        }else {
            contador = new ContadorSeguro();
        }

        // Creamos un array para los hilos
        Thread[] hilos = new Thread[NUM_HILOS];

        // Creamos las tareas
        for (int i=0; i< hilos.length; i++){
            hilos[i] = new Thread(() -> {
               for (int repeticion = 0; repeticion < REPETICIONES; repeticion++){
                   contador.incrementar();
               }
            }, "Hilo-" + (i+1));
        }

        // Arrancamos los hilos
        for (Thread hilo:hilos){
            hilo.start();
        }

        // Línea para hacer la prueba de provocar el fallo
        // hilos[0].interrupt();

        // Esperamos los hilos
        for (Thread hilo:hilos){
            hilo.join();
        }

        if (FALLO.get() != null) {
            throw new IllegalStateException("Fallo de la demostracion: ", FALLO.get());
        }

        // Numero total de incrementos solicitados
        int esperado = NUM_HILOS * REPETICIONES;

        // Numero total después de terminar los hilos
        int obtenido = contador.leer();

        System.out.println("Esperado: " + esperado);
        System.out.println("Obtenido: " + obtenido);


    }

}

// Explica con un ejemplo de dos incrementos cómo se pierde una actualización y por qué `volatile` no convierte
// `contador++` en una operación atómica.
/*
Con valor = 5, el Hilo 1 lee 5 y el Hilo 2 también lee 5, porque el Hilo 1 aún no ha escrito. Hilo 1 calcula 5 + 1 = 6
y escribe 6; Hilo 2 calcula igualmente 5 + 1 = 6 y escribe 6, pisando el valor de Hilo 1. El valor final es 6: se
pidieron 2 incrementos y solo cuenta 1, cuando lo correcto sería 7. Se ha perdido una actualización.

Porque `volatile` solo garantiza la visibilidad y el orden, pero NO garantiza ATOMICIDAD de la secuencia leer,
calcular, escribir. Para ello se debe de usar `synchronized` que hace que solo un hilo a la vez pueda ejecutar
el metodo por lo que el hilo que entra lee, calcula y escribe y cuando termina empieza el otro hilo.
 */
