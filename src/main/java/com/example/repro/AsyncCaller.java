package com.example.repro;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import org.springframework.stereotype.Component;

@Component
public class AsyncCaller {

    private final FooServiceClient client;
    private final Executor executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "async-caller");
        t.setDaemon(true);
        return t;
    });

    public AsyncCaller(FooServiceClient client) {
        this.client = client;
    }

    public CompletableFuture<String> callAsync() {
        return CompletableFuture.supplyAsync(client::getGreeting, executor);
    }
}
