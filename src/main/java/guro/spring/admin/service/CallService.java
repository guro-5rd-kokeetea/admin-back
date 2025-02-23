package guro.spring.admin.service;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeoutException;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
public class CallService {
    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    public SseEmitter registerEmitter() {
        // SseEmitter 생성. (60초 시간 제한)
        SseEmitter emitter = new SseEmitter(60000L);

        // SseEmitter 종료 시 이벤트 처리
        emitter.onCompletion(() -> {
            synchronized (this.emitters) {
                this.emitters.remove(emitter);
            }
        });

        // SseEmitter 타임아웃 시 이벤트 처리
        emitter.onTimeout(() -> {
            emitter.completeWithError(new TimeoutException("요청 시간 초과"));
            synchronized (this.emitters) {
                this.emitters.remove(emitter);
            }
        });

        // emitters 동기화
        synchronized (this.emitters) {
            // emitters에 SseEmitter 추가
            emitters.add(emitter);
        }
        return emitter;
    }

    public void sendToAllEmitters(String message) {
        // emitters 동기화
        synchronized (this.emitters) {
            // 모든 SseEmitter에 메시지 전송
            for (SseEmitter emitter : emitters) {
                try {
                    emitter.send(SseEmitter.event().data(new CallMessage(message)));
                } catch (IOException e) {
                    // SseEmitter 전송 중 오류 발생 시 해당 SseEmitter 제거
                    emitters.remove(emitter);
                }
            }
        }
    }

    private record CallMessage(String message) {
    }
}
