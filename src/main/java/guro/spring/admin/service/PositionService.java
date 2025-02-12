package guro.spring.admin.service;

import guro.spring.admin.entity.Position;
import guro.spring.admin.exception.CustomException;
import guro.spring.admin.exception.ErrorEnum;
import guro.spring.admin.repository.PositionRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PositionService {
    private final PositionRepo positionRepo;

    /**
     * 직급 이름으로 직급이 유효한지 확인합니다.
     */
    public Position getPositionByName(String name) {
        return positionRepo.findByName(name)
                .orElseThrow(() -> new CustomException(ErrorEnum.POSITION_NOT_FOUND));
    }
}
