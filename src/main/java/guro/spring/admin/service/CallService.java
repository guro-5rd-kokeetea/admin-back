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
     * 비동기적으로 호출 메시지를 가져옵니다.
     * 메시지가 설정될 때까지 1초 간격으로 대기합니다.
     * 메시지가 설정되면 메시지를 반환하고, 메시지를 빈 문자열로 초기화합니다.
     *
     * @return 설정된 메시지를 포함하는 CompletableFuture 객체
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
        return CompletableFuture.completedFuture(msg);
    }
}
