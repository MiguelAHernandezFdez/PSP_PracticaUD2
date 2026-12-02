import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class ParteD {
    private static final int NUM_CONSUMIDORES = 2; // C, dato sacado del README.md
    private static final int CAPACIDAD = 3;
    private static final int NUM_PEDIDOS = 29; // N, dato sacado del README.md
    private static final int FIN = -1; // Centinela

    static class Resumen{
        // Los "NUM_CONSUMIDORES" que modifican estos campos
        private int cantidad;
        private int suma;

        synchronized void registrar(int dato){
            // Los dos cambios quedan protegidos por el monitor
            cantidad++;
            suma += dato;
        }

        synchronized void mostrarTrasJoin(){
            System.out.println("PROCESADOS = " + cantidad + " SUMA = " + suma);
        }
    }

    public static void main(String[] args) throws InterruptedException {
        // La cola admite la cantidad de "CAPACIDAD" de elementos a la vez, aunque se envien la cantidad de "NUM_PEDIDOS"
        BlockingQueue<Integer> cola = new ArrayBlockingQueue<>(CAPACIDAD);

        // Todos los consumidores registran los datos en el mismo resumen
        Resumen resumen = new Resumen();

        Thread productor = new Thread(() -> {
            try {
                for (int numero = 1; numero <= NUM_PEDIDOS; numero++) {
                    cola.put(numero);
                }

                // Cada consumidor necesita su propia señal de salida
                for (int i = 0; i < NUM_CONSUMIDORES; i++){
                    cola.put(FIN);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Hilo-Productor");

        Runnable prepararPedidos = () -> {
            try {
                while (true){
                    // Esperamos si hay todavia pedidos disponibles
                    int pedido = cola.take();

                    // Comprobamos el identificador para ver si hemos llegado al final
                    if (pedido == FIN){
                        return;
                    }

                    resumen.registrar(pedido);
                }
            }catch (InterruptedException e){
                Thread.currentThread().interrupt();
            }
        };

        Thread [] consumidores = new Thread[NUM_CONSUMIDORES];

        for (int i = 0; i < consumidores.length; i++) {
            consumidores[i] = new Thread(prepararPedidos, "Consumidor-" + (i+1));
            consumidores[i].start();
        }

        productor.start();

        try {
            productor.join();

            for (Thread consumidor : consumidores){
                consumidor.join();
            }
        }finally {
            productor.interrupt();
            for (Thread consumidor : consumidores){
                consumidor.interrupt();
            }
        }

        resumen.mostrarTrasJoin();
    }
}
