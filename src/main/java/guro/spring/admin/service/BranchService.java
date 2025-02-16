package guro.spring.admin.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import guro.spring.admin.dto.repo.BranchInventoryRepoDTO;
import guro.spring.admin.dto.repo.BranchRepoDTO;
import guro.spring.admin.dto.repo.StockOrderRepoDTO;
import guro.spring.admin.dto.req.BranchRegisterReq;
import guro.spring.admin.dto.req.BranchUpdateReq;
import guro.spring.admin.dto.req.StockOrderReq;
import guro.spring.admin.dto.resp.LoginSuccessResp;
import guro.spring.admin.entity.Branch;
import guro.spring.admin.entity.Ingredient;
import guro.spring.admin.enums.BranchStatus;
import guro.spring.admin.exception.CustomException;
import guro.spring.admin.repository.BranchRepo;
import guro.spring.admin.util.JwtUtil;
import lombok.RequiredArgsConstructor;

import guro.spring.admin.exception.ErrorEnum;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BranchService {
    private final ProductOrderService productOrderService;
    private final BranchRepo branchRepo;
    private final BranchInventoryService branchInventoryService;
    private final StockOrderService stockOrderService;
    private final IngredientService ingredientService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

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

        Branch branch = branchRepo.findById((Long) auth.getPrincipal())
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
     * 13번(본사)
     * 전체 재고 목록 조회
     * 
     * @return 지점의 재고 목록
     */
    public List<BranchInventoryRepoDTO.Ingredients> getBranchInventories() {
        return branchInventoryService.getBranchInventories(null);
    }

    /**
     * 14번
     * 지점의 발주 내역 조회
     * 
     * @param branchId 조회할 지점의 ID
     * @param pageable 페이지네이션 정보를 담은 객체
     * @return 지점의 발주 내역
     */
    public Page<StockOrderRepoDTO.StockOrders> getStockOrders(long branchId, Pageable pageable) {
        Branch branch = findBranchIdOrException(branchId);
        return stockOrderService.getStockOrders(branch, pageable);
    }

    /**
     * 14번(본사)
     * 전체 지점의 발주 내역 조회
     *
     * @param pageable 페이지네이션 정보를 담은 객체
     * @return 전체 지점의 발주 내역
     */
    public Page<StockOrderRepoDTO.StockOrders> getStockOrdersAll(Pageable pageable) {
        return stockOrderService.getStockOrders(null, pageable);
    }

    /**
     * 42번
     * 특정 지점에서 발주 요청 (지점만 가능)
     * 
     * @param branchId     발주 요청을 하는 지점의 ID
     * @param ingredientId 발주할 재료의 ID
     * @param quantity     발주 수량
     * @throws CustomException 지점 ID 또는 재료 ID가 존재하지 않을 경우 ErrorEnum.BRANCH_NOT_FOUND
     *                         또는 ErrorEnum.INGREDIENT_NOT_FOUND와 함께 발생
     */
    public void requestStockOrder(long branchId, StockOrderReq req) {
        Branch branch = findBranchIdOrException(branchId);
        Ingredient ingredient = ingredientService.findIngredientIdOrException(req.ingredientId());
        stockOrderService.requestStockOrder(branch, ingredient, req.quantity());
    }

    /**
     * 5번
     * 전체 지점 수 조회
     * 
     * @return 전체 지점 수
     */
    public long getAllBranchCount() {
        return branchRepo.count();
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
        branch.updateBranch(req.name(), req.phone(), req.status());
        branchRepo.save(branch);
    }

    /**
     * 20번
     * 지점 등록 (본사만 가능)
     * 
     * @param req 등록할 지점 정보
     */
    @Transactional
    public void registerBranch(BranchRegisterReq req) {
        Branch branch = Branch.builder()
                .email(req.email())
                .password(req.password())
                .name(req.name())
                .address(req.address())
                .phone(req.phone())
                .status(BranchStatus.영업)
                .build();
        branchRepo.save(branch);
    }

    

    /**
     * 지점의 최근 7일간 매출 성장률 추이를 계산하여 반환합니다.
     *
     * @param branchId 조회할 지점의 ID
     * @param today    기준 날짜
     * @return 최근 7일간의 일별 매출 성장률을 담은 List (과거부터 현재 순으로 정렬)
     *         각 요소는 해당 일자의 전년 대비 매출 성장률을 백분율로 나타낸 Double 값
     */
    public List<Double> getSalesGrowthTrend7Days(long branchId) {
        LocalDate today = LocalDate.now();
        Branch branch = findBranchIdOrException(branchId);
        List<Double> growthRateList = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            growthRateList.add(calculateDaySalesIncreaseRate(branch, today.minusDays(i)));
        }
        return growthRateList;
    }

    /**
     * 특정 지점의 전일 대비 일일 매출 증가율을 계산합니다.
     *
     * @param branch 매출 증가율을 계산할 지점 엔티티
     * @param date   매출 증가율을 계산할 날짜
     * @return 전일 대비 매출 증가율(백분율). 전일 매출이 0이거나
     *         산술 예외가 발생하는 경우 0.0을 반환
     */
    private Double calculateDaySalesIncreaseRate(Branch branch, LocalDate date) {
        LocalDate prevDate = date.minusDays(1);
        long prevDaySales = productOrderService.getDayTotalSalesFromBranch(branch, prevDate);
        long curDaySales = productOrderService.getDayTotalSalesFromBranch(branch, date);
        try {
            double increasePercentage = (curDaySales - prevDaySales) * 100 / prevDaySales;
            return increasePercentage;
        } catch (ArithmeticException e) {
            return 0.0;
        }
    }

    public Branch getBranchByName(String branchName) {
        return branchRepo.findByName(branchName).orElse(null);
    }
}
