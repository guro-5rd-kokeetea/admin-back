package guro.spring.admin.service;

import java.util.List;

import guro.spring.admin.dto.repo.BranchRepoDTO;
import guro.spring.admin.dto.req.BranchRegisterReq;
import guro.spring.admin.dto.req.BranchUpdateReq;
import guro.spring.admin.dto.resp.LoginSuccessResp;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.enums.Authority;
import guro.spring.admin.enums.BranchStatus;
import guro.spring.admin.exception.CustomException;
import guro.spring.admin.repository.BranchRepo;
import guro.spring.admin.util.JwtUtil;
import lombok.RequiredArgsConstructor;

import guro.spring.admin.exception.ErrorEnum;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BranchService {
    private final BranchRepo branchRepo;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    /**
     * 주어진 이메일과 비밀번호를 사용하여 로그인합니다.
     * 인증에 성공하면 로그인한 지점의 정보를 포함한 응답 객체를 반환합니다.
     *
     * @param email    로그인할 사용자의 이메일
     * @param password 로그인할 사용자의 비밀번호
     * @return 로그인 성공 시 로그인한 지점의 정보를 포함한 LoginSuccessResp 객체
     * @throws CustomException 이메일 또는 비밀번호가 잘못된 경우 ErrorEnum.BRANCH_NOT_FOUND와 함께 발생
     */
    public LoginSuccessResp login(String email, String password) {
        Authentication auth = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(email, password));

        Branch branch = branchRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new CustomException(ErrorEnum.BRANCH_NOT_FOUND));

        return LoginSuccessResp.builder()
                .branchId(branch.getId())
                .branchName(branch.getName())
                .token(jwtUtil.createToken(branch))
                .authority(branch.getAuthority())
                .build();
    }

    /**
     * ID로 지점을 찾거나 찾지 못할 경우 CustomException을 발생시킵니다.
     *
     * @param branchId 찾고자 하는 지점의 ID
     * @return 찾은 지점 엔티티
     * @throws CustomException 주어진 ID의 지점이 존재하지 않을 경우 ErrorEnum.BRANCH_NOT_FOUND와 함께
     *                         발생
     */
    public Branch findBranchIdOrException(long branchId) {
        return branchRepo.findById(branchId).orElseThrow(() -> new CustomException(ErrorEnum.BRANCH_NOT_FOUND));
    }

    /**
     * 8번
     * 청구 금액을 기준으로 내림차순 정렬된 상위 10개 지점을 조회합니다.
     *
     * @return 청구 금액이 가장 높은 순으로 정렬된 최대 10개의
     *         {@link BranchRepoDTO.BranchAndTotalSales} 엔티티 목록
     */
    public List<BranchRepoDTO.BranchAndTotalSales> getTop10ByOrderByBilledAmount() {
        return branchRepo.findTop10ByOrderByBilledAmountDesc();
    }

    /**
     * 5번
     * 전체 지점 수 조회
     * 
     * @return 전체 지점 수
     */
    public long getAllBranchCount() {
        return branchRepo.countByAuthority(Authority.USER);
    }

    /**
     * 17번
     * 전체 지점 조회
     * 
     * @return 전체 지점 목록
     */
    public List<BranchRepoDTO.BranchInfo> getAllBranches() {
        return branchRepo.findAllBranches();
    }

    /**
     * 18번
     * 특정 지점 상세보기
     * 
     * @param branchId 조회할 지점의 ID
     * @return 지점 상세 정보
     * @throws CustomException 지점 ID가 존재하지 않을 경우 ErrorEnum.BRANCH_NOT_FOUND와 함께 발생
     */
    public BranchRepoDTO.BranchDetail getBranchDetail(long branchId) {
        findBranchIdOrException(branchId); // 지점 ID 유효성 검사
        return branchRepo.findBranchDetailById(branchId);
    }

    /**
     * 19번
     * 특정 지점 정보 수정(지점명, 연락처, 상태)
     * 
     * @param branchId 수정할 지점의 ID
     * @param req      수정할 지점 정보
     */
    @Transactional
    public void updateBranch(long branchId, BranchUpdateReq req) {
        Branch branch = findBranchIdOrException(branchId);
        if(req.name() != null) branch.updateName(req.name());
        if(req.phone() != null) branch.updatePhone(req.phone());
        if(req.status() != null) branch.updateStatus(req.status());
        branchRepo.save(branch);
    }

    /**
     * 20번
     * 지점 등록 (본사만 가능)
     * 
     * @param req 등록할 지점 정보
     */
    @Transactional
    public Branch registerBranch(BranchRegisterReq req) {
        Branch branch = Branch.builder()
                .email(req.email())
                .password(passwordEncoder.encode(req.password()))
                .name(req.name())
                .address(req.address())
                .phone(req.phone())
                .status(BranchStatus.영업)
                .build();
        return branchRepo.save(branch);
    }

    public Branch getBranchByName(String branchName) {
        return branchRepo.findByNameAndAuthority(branchName, Authority.USER).orElse(null);
    }
}
