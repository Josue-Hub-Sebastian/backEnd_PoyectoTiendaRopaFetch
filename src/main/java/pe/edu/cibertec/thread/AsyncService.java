package pe.edu.cibertec.thread;

import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class AsyncService {

    private final ExecutorService executorService =
            Executors.newFixedThreadPool(5);

    public void ejecutarTarea(Runnable tarea){

        executorService.submit(tarea);

    }

}