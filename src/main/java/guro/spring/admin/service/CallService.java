package guro.spring.admin.service;

import java.util.concurrent.CompletableFuture;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import guro.spring.admin.component.Call;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CallService {
    private final Call call;

    public synchronized void newCall(String message) {
        call.setMessage(message);
        notifyAll();
    }

    /**
     * 비동기적으로 call 객체에서 메시지를 가져옵니다.
     * 현재 메시지가 비어 있는 경우 메시지가 사용 가능할 때까지 대기합니다.
     * 
     * @return 가져온 메시지를 포함하는 CompletableFuture.
     */
    @Async
    public synchronized CompletableFuture<String> getMessage() {
        while (true) {
            if (call.getMessage().isEmpty()) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            } else {
                break;
            }
        }
        String msg = call.getMessage();
        call.setMessage("");
        notifyAll();
        return CompletableFuture.completedFuture(msg);
    }
}
