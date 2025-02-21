package guro.spring.admin.service;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import org.springframework.stereotype.Service;

import guro.spring.admin.exception.CustomException;
import guro.spring.admin.exception.ErrorEnum;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CallService {

    private final BlockingQueue<String> messageQueue = new LinkedBlockingQueue<>();

    public void newCall(String message) {
        messageQueue.offer(message); // 큐에 메시지 추가. 큐가 가득 차면 false 반환 (선택 사항)
    }

    public String getMessage() {
        try {
            return messageQueue.take(); // 큐에서 메시지를 가져옴. 큐가 비어있으면 대기.
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CustomException(ErrorEnum.INTERRUPTED);
        }
    }
}