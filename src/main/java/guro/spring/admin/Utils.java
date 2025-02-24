package guro.spring.admin;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class Utils {
    /**
     * 주어진 날짜가 속한 달의 첫 날짜와 마지막 날짜를 포함하는 리스트를 반환합니다.
     * 
     * @param today 기준이 되는 날짜
     * @return 두 개의 LocalDate 객체를 포함하는 리스트:
     *         - 첫 번째 요소: 해당 월의 첫 날
     *         - 두 번째 요소: 해당 월의 마지막 날
     */
    public List<LocalDate> getCurrentMonthDates(LocalDate today) {
        List<LocalDate> dates = new ArrayList<>();
        LocalDate startDate = today.withDayOfMonth(1);
        LocalDate endDate = today.withDayOfMonth(today.lengthOfMonth());
        dates.add(startDate);
        dates.add(endDate);
        return dates;
    }

    /**
     * 주어진 날짜를 기준으로 이전 달의 첫 날짜와 마지막 날짜를 포함하는 리스트를 반환합니다.
     *
     * @param today 기준이 되는 날짜
     * @return 두 개의 LocalDate 객체를 포함하는 리스트:
     *         index 0: 이전 달의 첫째 날
     *         index 1: 이전 달의 마지막 날
     */
    public List<LocalDate> getPreviousMonthDates(LocalDate today) {
        List<LocalDate> dates = new ArrayList<>();
        LocalDate startDate = today.minusMonths(1).withDayOfMonth(1);
        LocalDate endDate = today.minusMonths(1).withDayOfMonth(today.minusMonths(1).lengthOfMonth());
        dates.add(startDate);
        dates.add(endDate);
        return dates;
    }

    /**
     * 주어진 날짜가 속한 주의 시작일(일요일)과 종료일(토요일)을 반환합니다.
     *
     * @param today 기준이 되는 날짜
     * @return 두 개의 LocalDate 객체를 포함하는 리스트:
     *         index 0: 해당 주의 일요일 날짜
     *         index 1: 해당 주의 토요일 날짜
     */
    public List<LocalDate> generateWeekDateRange(LocalDate today) {
        List<LocalDate> dates = new ArrayList<>();
        LocalDate startDate = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        LocalDate endDate = startDate.plusDays(6);
        dates.add(startDate);
        dates.add(endDate);
        return dates;
    }

    /**
     * 특정 연도의 특정 월의 첫 날짜와 마지막 날짜를 포함하는 리스트를 반환합니다.
     * 
     * @param year 연도
     * @param month 월 (1-12)
     * @return 두 개의 LocalDate 객체를 포함하는 리스트:
     *         - 첫 번째 요소: 해당 월의 첫 날
     *         - 두 번째 요소: 해당 월의 마지막 날
     */
    public List<LocalDate> getMonthDates(int year, int month) {
        List<LocalDate> dates = new ArrayList<>();
        LocalDate date = LocalDate.of(year, month, 1);
        dates.add(date);  // 첫 날
        dates.add(date.withDayOfMonth(date.lengthOfMonth()));  // 마지막 날
        return dates;
    }
}
