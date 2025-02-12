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
     * 직책명으로 Position 엔티티를 조회합니다.
     *
     * @param name 검색할 직책명
     * @return 주어진 이름과 일치하는 Position 엔티티
     * @throws CustomException 주어진 이름의 직책이 존재하지 않을 경우 ErrorEnum.POSITION_NOT_FOUND와 함께 발생
     */
    public Position getPositionByName(String name) {
        return positionRepo.findByName(name)
                .orElseThrow(() -> new CustomException(ErrorEnum.POSITION_NOT_FOUND));
    }
}
