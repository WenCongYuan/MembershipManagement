package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.constant.MemberLevelConstant;
import com.example.dto.DashboardDTO;
import com.example.dto.LevelCountDTO;
import com.example.dto.TrendDataDTO;
import com.example.entity.ConsumeRecord;
import com.example.entity.MemberInfo;
import com.example.entity.RechargeRecord;
import com.example.mapper.ConsumeRecordMapper;
import com.example.mapper.MemberInfoMapper;
import com.example.mapper.RechargeRecordMapper;
import com.example.service.VisualizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class VisualizationServiceImpl implements VisualizationService {

    private static final int TREND_DAYS = 7;

    @Autowired
    private RechargeRecordMapper rechargeRecordMapper;
    @Autowired
    private ConsumeRecordMapper consumeRecordMapper;
    @Autowired
    private MemberInfoMapper memberInfoMapper;

    /**
     * 按日统计充值/消费趋势
     */
    @Override
    public List<TrendDataDTO> getTrendData(Date startTime, Date endTime) {
        List<TrendDataDTO> trendList = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        List<RechargeRecord> rechargeList = queryRechargeByTime(startTime, endTime);
        Map<String, Double> rechargeMap = new HashMap<>();
        for (RechargeRecord record : rechargeList) {
            if (record.getRechargeTime() == null || record.getRechargeAmount() == null) {
                continue;
            }
            String date = sdf.format(record.getRechargeTime());
            rechargeMap.merge(date, record.getRechargeAmount().doubleValue(), Double::sum);
        }

        List<ConsumeRecord> consumeList = queryConsumeByTime(startTime, endTime);
        Map<String, Double> consumeMap = new HashMap<>();
        for (ConsumeRecord record : consumeList) {
            if (record.getConsumeTime() == null) {
                continue;
            }
            String date = sdf.format(record.getConsumeTime());
            double amount = getConsumeAmount(record).doubleValue();
            consumeMap.merge(date, amount, Double::sum);
        }

        Set<String> allDates = new TreeSet<>();
        allDates.addAll(rechargeMap.keySet());
        allDates.addAll(consumeMap.keySet());

        for (String date : allDates) {
            TrendDataDTO dto = new TrendDataDTO();
            dto.setDate(date);
            dto.setRechargeAmount(rechargeMap.getOrDefault(date, 0.0));
            dto.setConsumeAmount(consumeMap.getOrDefault(date, 0.0));
            trendList.add(dto);
        }

        return trendList;
    }

    /**
     * 统计会员等级分布
     */
    @Override
    public List<LevelCountDTO> getLevelCountData() {
        List<MemberInfo> memberList = memberInfoMapper.selectList(null);
        Map<String, Integer> levelMap = initLevelMap();

        if (!CollectionUtils.isEmpty(memberList)) {
            for (MemberInfo member : memberList) {
                String level = resolveMemberLevel(member);
                levelMap.merge(level, 1, Integer::sum);
            }
        }

        List<LevelCountDTO> levelList = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : levelMap.entrySet()) {
            LevelCountDTO dto = new LevelCountDTO();
            dto.setLevel(entry.getKey());
            dto.setCount(entry.getValue());
            levelList.add(dto);
        }
        return levelList;
    }

    /**
     * 获取运营看板数据
     */
    @Override
    public DashboardDTO getDashboardData() {
        DashboardDTO dto = new DashboardDTO();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String today = sdf.format(new Date());

        List<MemberInfo> memberList = memberInfoMapper.selectList(null);
        dto.setTotalMember(memberList == null ? 0 : memberList.size());

        List<RechargeRecord> allRecharge = rechargeRecordMapper.selectList(null);
        BigDecimal totalRecharge = sumRechargeAmount(allRecharge);
        dto.setTotalRecharge(totalRecharge);

        List<ConsumeRecord> allConsume = consumeRecordMapper.selectList(null);
        BigDecimal totalConsume = sumConsumeAmount(allConsume);
        dto.setTotalConsume(totalConsume);

        int todayTradeCount = 0;
        if (!CollectionUtils.isEmpty(allRecharge)) {
            for (RechargeRecord record : allRecharge) {
                if (record.getRechargeTime() != null
                        && today.equals(sdf.format(record.getRechargeTime()))) {
                    todayTradeCount++;
                }
            }
        }
        if (!CollectionUtils.isEmpty(allConsume)) {
            for (ConsumeRecord record : allConsume) {
                if (record.getConsumeTime() != null
                        && today.equals(sdf.format(record.getConsumeTime()))) {
                    todayTradeCount++;
                }
            }
        }
        dto.setTodayTradeCount(todayTradeCount);

        return dto;
    }

    /**
     * 6维度可视化统计（会员等级、总金额、近7天趋势、余额TOP5、消费类型）
     */
    @Override
    public Map<String, Object> getStatAllData() {
        Map<String, Object> result = new HashMap<>();

        List<MemberInfo> memberList = memberInfoMapper.selectList(null);
        List<RechargeRecord> rechargeList = rechargeRecordMapper.selectList(null);
        List<ConsumeRecord> consumeList = consumeRecordMapper.selectList(null);

        result.put("levelData", buildLevelChartData(memberList));
        result.put("amountData", Arrays.asList(
                sumRechargeAmount(rechargeList),
                sumConsumeAmount(consumeList)
        ));

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, -(TREND_DAYS - 1));
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date startDate = cal.getTime();

        LambdaQueryWrapper<RechargeRecord> rechargeWrapper = new LambdaQueryWrapper<>();
        rechargeWrapper.ge(RechargeRecord::getRechargeTime, startDate);
        List<RechargeRecord> recentRecharge = rechargeRecordMapper.selectList(rechargeWrapper);

        LambdaQueryWrapper<ConsumeRecord> consumeWrapper = new LambdaQueryWrapper<>();
        consumeWrapper.ge(ConsumeRecord::getConsumeTime, startDate);
        List<ConsumeRecord> recentConsume = consumeRecordMapper.selectList(consumeWrapper);

        LinkedHashMap<String, Integer> rechargeTrendMap = initRecentDayAmountMap();
        SimpleDateFormat chartDateFormat = new SimpleDateFormat("M/d");
        for (RechargeRecord record : recentRecharge) {
            if (record.getRechargeTime() == null || record.getRechargeAmount() == null) {
                continue;
            }
            String dateStr = chartDateFormat.format(record.getRechargeTime());
            rechargeTrendMap.merge(dateStr, record.getRechargeAmount().intValue(), Integer::sum);
        }

        LinkedHashMap<String, Integer> consumeTrendMap = initRecentDayAmountMap();
        for (ConsumeRecord record : recentConsume) {
            if (record.getConsumeTime() == null) {
                continue;
            }
            String dateStr = chartDateFormat.format(record.getConsumeTime());
            consumeTrendMap.merge(dateStr, getConsumeAmount(record).intValue(), Integer::sum);
        }

        result.put("rechargeTrend", new ArrayList<>(rechargeTrendMap.values()));
        result.put("consumeTrend", new ArrayList<>(consumeTrendMap.values()));
        result.put("trendDates", new ArrayList<>(rechargeTrendMap.keySet()));
        result.put("balanceTop5", buildBalanceTop5(memberList));
        result.put("consumeTypeData", buildConsumeTypeData(consumeList));

        return result;
    }

    private List<Map<String, Object>> buildLevelChartData(List<MemberInfo> memberList) {
        Map<String, Integer> levelCount = initLevelMap();
        if (!CollectionUtils.isEmpty(memberList)) {
            for (MemberInfo member : memberList) {
                levelCount.merge(resolveMemberLevel(member), 1, Integer::sum);
            }
        }

        List<Map<String, Object>> levelData = new ArrayList<>();
        levelCount.forEach((level, count) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("name", level);
            item.put("value", count);
            levelData.add(item);
        });
        return levelData;
    }

    private List<Map<String, Object>> buildBalanceTop5(List<MemberInfo> memberList) {
        if (CollectionUtils.isEmpty(memberList)) {
            return Collections.emptyList();
        }
        return memberList.stream()
                .filter(m -> m.getBalance() != null)
                .sorted((m1, m2) -> m2.getBalance().compareTo(m1.getBalance()))
                .limit(5)
                .map(member -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("name", member.getName() == null ? "未知" : member.getName());
                    item.put("balance", member.getBalance().intValue());
                    return item;
                })
                .collect(Collectors.toList());
    }

    private List<Map<String, Object>> buildConsumeTypeData(List<ConsumeRecord> consumeList) {
        Map<String, BigDecimal> typeAmount = new HashMap<>();
        if (!CollectionUtils.isEmpty(consumeList)) {
            for (ConsumeRecord record : consumeList) {
                String type = record.getConsumeType() == null ? "其他" : record.getConsumeType();
                typeAmount.merge(type, getConsumeAmount(record), BigDecimal::add);
            }
        }

        List<Map<String, Object>> consumeTypeData = new ArrayList<>();
        typeAmount.forEach((type, amount) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("name", type);
            item.put("value", amount.intValue());
            consumeTypeData.add(item);
        });
        return consumeTypeData;
    }

    private Map<String, Integer> initLevelMap() {
        Map<String, Integer> levelMap = new LinkedHashMap<>();
        levelMap.put(MemberLevelConstant.LEVEL_NORMAL, 0);
        levelMap.put(MemberLevelConstant.LEVEL_SILVER, 0);
        levelMap.put(MemberLevelConstant.LEVEL_GOLD, 0);
        return levelMap;
    }

    private LinkedHashMap<String, Integer> initRecentDayAmountMap() {
        LinkedHashMap<String, Integer> map = new LinkedHashMap<>();
        SimpleDateFormat sdf = new SimpleDateFormat("M/d");
        for (int i = TREND_DAYS - 1; i >= 0; i--) {
            Calendar tempCal = Calendar.getInstance();
            tempCal.add(Calendar.DATE, -i);
            map.put(sdf.format(tempCal.getTime()), 0);
        }
        return map;
    }

    private String resolveMemberLevel(MemberInfo member) {
        if (member.getMemberLevel() != null) {
            return member.getMemberLevel();
        }
        if (member.getCurrentLevel() != null) {
            return member.getCurrentLevel();
        }
        return MemberLevelConstant.LEVEL_NORMAL;
    }

    private BigDecimal getConsumeAmount(ConsumeRecord record) {
        if (record.getConsumeAmount() != null) {
            return record.getConsumeAmount();
        }
        if (record.getActualAmount() != null) {
            return record.getActualAmount();
        }
        return BigDecimal.ZERO;
    }

    private BigDecimal sumRechargeAmount(List<RechargeRecord> records) {
        if (CollectionUtils.isEmpty(records)) {
            return BigDecimal.ZERO;
        }
        return records.stream()
                .map(RechargeRecord::getRechargeAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumConsumeAmount(List<ConsumeRecord> records) {
        if (CollectionUtils.isEmpty(records)) {
            return BigDecimal.ZERO;
        }
        return records.stream()
                .map(this::getConsumeAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<RechargeRecord> queryRechargeByTime(Date startTime, Date endTime) {
        LambdaQueryWrapper<RechargeRecord> wrapper = new LambdaQueryWrapper<>();
        if (startTime != null) {
            wrapper.ge(RechargeRecord::getRechargeTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(RechargeRecord::getRechargeTime, endTime);
        }
        return rechargeRecordMapper.selectList(wrapper);
    }

    private List<ConsumeRecord> queryConsumeByTime(Date startTime, Date endTime) {
        LambdaQueryWrapper<ConsumeRecord> wrapper = new LambdaQueryWrapper<>();
        if (startTime != null) {
            wrapper.ge(ConsumeRecord::getConsumeTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(ConsumeRecord::getConsumeTime, endTime);
        }
        return consumeRecordMapper.selectList(wrapper);
    }
}
