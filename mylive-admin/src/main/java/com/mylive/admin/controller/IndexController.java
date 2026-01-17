package com.mylive.admin.controller;

import com.mylive.entity.dto.TokenUserInfoDto;
import com.mylive.entity.enums.StatisticsTypeEnum;
import com.mylive.entity.po.StatisticsInfo;
import com.mylive.entity.query.StatisticsInfoQuery;
import com.mylive.entity.vo.ResponseVO;
import com.mylive.service.StatisticsInfoService;
import com.mylive.utils.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/index")
@Validated
@Slf4j
public class IndexController extends ABaseController{

    @Resource
    private StatisticsInfoService statisticsInfoService;

    @RequestMapping("/getActualTimeStatisticsInfo")
    public ResponseVO getActualTimeStatisticsInfo(){
        String preDate = DateUtil.getBeforeDayDate(1);
        StatisticsInfoQuery statisticsInfoQuery = new StatisticsInfoQuery();
        statisticsInfoQuery.setStatisticsDate(preDate);
        List<StatisticsInfo> preDayData = statisticsInfoService.findListTotalInfoByParam(statisticsInfoQuery);

        Integer userCount = statisticsInfoService.findCountByParam(new StatisticsInfoQuery());
        preDayData.forEach(item->{
            if (StatisticsTypeEnum.FANS.getType().equals(item.getDataType())){
                item.setStatisticsCount(userCount);
            }
        });

        Map<Integer,Integer> statisticsInfoMap = preDayData.stream().collect(Collectors.toMap(StatisticsInfo::getDataType, StatisticsInfo::getStatisticsCount,
                (item1, item2)-> item2));

       Map<String,Integer> totalCountInfo = statisticsInfoService.getStatisicsData(null);


        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("preDayData",statisticsInfoMap);
        resultMap.put("totalCountInfo",totalCountInfo);
        return getSuccessResponseVO(resultMap);
    }


    @RequestMapping("/getWeekStatisticsInfo")
    public ResponseVO getWeekStatisticsInfo(Integer dataType){


        List<String>  dateList = DateUtil.getBeforeDatesList(7);

        StatisticsInfoQuery statisticsInfoQuery = new StatisticsInfoQuery();
        statisticsInfoQuery.setDataType(dataType);
        statisticsInfoQuery.setStatisticsDateStart(dateList.get(0));
        statisticsInfoQuery.setStatisticsDateEnd(dateList.get(dateList.size()-1));
        statisticsInfoQuery.setOrderBy("statistics_date asc");
        List<StatisticsInfo> weekData=null;
        if (!StatisticsTypeEnum.FANS.getType().equals(dataType)){
         weekData = statisticsInfoService.findListTotalInfoByParam(statisticsInfoQuery);
        }else {
        weekData = statisticsInfoService.findUserCountTotalInfoByParam(statisticsInfoQuery);
        }
        Map<String,StatisticsInfo> dataMap = weekData.stream().collect(Collectors.toMap(item->item.getStatisticsDate(), Function.identity(),(data1,data2) -> data2));

        List<StatisticsInfo>  resultDataList = new ArrayList<>();
        for (String date : dateList){
            StatisticsInfo dataItem = dataMap.get(date);
            if (dataItem == null){
                dataItem = new StatisticsInfo();
                dataItem.setStatisticsCount(0);
                dataItem.setStatisticsDate(date);
            }
            resultDataList.add(dataItem);
        }
        return getSuccessResponseVO(resultDataList);
    }




}
