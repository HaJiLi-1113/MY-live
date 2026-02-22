package com.mylive.component;

import com.mylive.entity.config.AppConfig;
import com.mylive.entity.config.EsConfiguration;
import com.mylive.entity.constants.Constants;
import com.mylive.entity.dto.VideoInfoDto;
import com.mylive.entity.enums.PageSize;
import com.mylive.entity.enums.SearchOrderTypeEnum;
import com.mylive.entity.po.SerInfo;
import com.mylive.entity.po.VideoInfo;
import com.mylive.entity.query.SerInfoQuery;
import com.mylive.entity.query.SimplePage;
import com.mylive.entity.vo.PaginationResultVO;
import com.mylive.exception.BusinessException;
import com.mylive.mappers.SerInfoMapper;
import com.mylive.utils.CopyTools;
import com.mylive.utils.JsonUtils;
import com.mylive.utils.StringTools;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.get.GetResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.CreateIndexRequest;
import org.elasticsearch.client.indices.CreateIndexResponse;
import org.elasticsearch.client.indices.GetIndexRequest;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.script.Script;
import org.elasticsearch.script.ScriptType;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.elasticsearch.xcontent.XContentType;
import org.springframework.stereotype.Component;
import org.elasticsearch.action.get.GetRequest;

import javax.annotation.Resource;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Slf4j
public class EsSearchComponent {

    @Resource
    private AppConfig appConfig;

    @Resource
    private RestHighLevelClient restHighLevelClient;

    @Resource
    private SerInfoMapper serInfoMapper;
    
    @Resource
    private EsConfiguration esConfiguration;
    
    private boolean isEsAvailable() {
        return esConfiguration != null && esConfiguration.isEsAvailable() && restHighLevelClient != null;
    }

    private Boolean isExistIndex(){
        if (!isEsAvailable()) {
            log.warn("Elasticsearch不可用，跳过索引检查");
            return false;
        }
        GetIndexRequest getIndexRequest = new GetIndexRequest(appConfig.getEsIndexVideoName());
        try {
            return restHighLevelClient.indices().exists(getIndexRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            log.error("检查ES索引存在性时发生异常", e);
            return false;
        }
    }

    public void createIndex() {
        if (!isEsAvailable()) {
            log.warn("Elasticsearch不可用，跳过索引创建");
            return;
        }
        
        try {
            if (isExistIndex()){
                return;
            }

            CreateIndexRequest request = new CreateIndexRequest(appConfig.getEsIndexVideoName());
             request.settings("{\n" +
                     "  \"analysis\": {\n" +
                     "    \"analyzer\": {\n" +
                     "      \"comma\": {\n" +
                     "        \"type\": \"pattern\",\n" +
                     "        \"pattern\": \",\"\n" +
                     "      }\n" +
                     "    }\n" +
                     "  }\n" +
                     "}", XContentType.JSON);

             request.mapping( "{\n" +
                     "  \"properties\": {\n" +
                     "    \"videoId\": {\n" +
                     "      \"type\": \"text\",\n" +
                     "      \"index\": false\n" +
                     "    },\n" +
                     "    \"userId\": {\n" +
                     "      \"type\": \"text\",\n" +
                     "      \"index\": false\n" +
                     "    },\n" +
                     "    \"videoCover\": {\n" +
                     "      \"type\": \"text\",\n" +
                     "      \"index\": false\n" +
                     "    },\n" +
                     "    \"videoName\": {\n" +
                     "      \"type\": \"text\",\n" +
                     "      \"analyzer\": \"ik_max_word\"\n" +
                     "    },\n" +
                     "    \"tags\": {\n" +
                     "      \"type\": \"text\",\n" +
                     "      \"analyzer\": \"comma\"\n" +
                     "    },\n" +
                     "    \"playcount\": {\n" +
                     "      \"type\": \"integer\",\n" +
                     "      \"index\": false\n" +
                     "    },\n" +
                     "    \"danmucount\": {\n" +
                     "      \"type\": \"integer\",\n" +
                     "      \"index\": false\n" +
                     "    },\n" +
                     "    \"collectCount\": {\n" +
                     "      \"type\": \"integer\",\n" +
                     "      \"index\": false\n" +
                     "    },\n" +
                     "    \"createTime\": {\n" +
                     "      \"type\": \"date\",\n" +
                     "      \"format\": \"yyyy-MM-dd HH:mm:ss\",\n" +
                     "      \"index\": false\n" +
                     "    }\n" +
                     "  }\n" +
                     "}", XContentType.JSON);

            CreateIndexResponse response = restHighLevelClient.indices().create(request, RequestOptions.DEFAULT);
            Boolean acknowledged =response.isAcknowledged();
            if ( !acknowledged ){
                log.warn("ES索引创建未被确认");
            }
            log.info("Elasticsearch索引创建成功: {}", appConfig.getEsIndexVideoName());
        } catch (Exception e) {
            log.error("初始化es异常",e);
            // 不抛出异常，允许应用在ES不可用时继续运行
        }
    }
    public void saveDoc(VideoInfo videoInfo){
        if (!isEsAvailable()) {
            log.debug("Elasticsearch不可用，跳过文档保存");
            return;
        }
        
        try {
            if (docExist(videoInfo.getVideoId())){
                updateDoc(videoInfo);
            }else {
                VideoInfoDto videoInfoEsDto = CopyTools.copy(videoInfo,VideoInfoDto.class);
                videoInfoEsDto.setCollectCount(0);
                videoInfoEsDto.setPlaycount(0);
                videoInfoEsDto.setDanmucount(0);
                IndexRequest indexRequest = new IndexRequest(appConfig.getEsIndexVideoName());
                indexRequest.id(videoInfo.getVideoId()).source(JsonUtils.convertObj2Json(videoInfoEsDto), XContentType.JSON);
                restHighLevelClient.index(indexRequest, RequestOptions.DEFAULT);
            }
        } catch (Exception e) {
            log.error("保存es异常",e);
            // 不抛出异常，允许应用在ES不可用时继续运行
        }
    }
    private Boolean docExist(String id) throws IOException {
        GetRequest getRequest = new GetRequest(appConfig.getEsIndexVideoName(),id);
        GetResponse getResponse = restHighLevelClient.get(getRequest, RequestOptions.DEFAULT);
        return getResponse.isExists();
    }

    private void updateDoc(VideoInfo videoInfo){
        try {
            videoInfo.setLastUpdateTime(null);
            videoInfo.setCreateTime(null);
            //这里用了反射,好好学
            Map<String,Object> dataMap = new HashMap<>();
            Field[] fields = videoInfo.getClass().getDeclaredFields();
            for (Field field : fields){
                String methodName = "get" + StringTools.upperCaseFirstLetter(field.getName());
                Method method = videoInfo.getClass().getMethod(methodName);
                Object object = method.invoke(videoInfo);
                if (object != null&& object instanceof String&& !StringTools.isEmpty(object.toString())|| object != null&& !(object instanceof String)){
                    dataMap.put(field.getName(),object);
                }
            }
            if (dataMap.isEmpty()){
                return;
            }
            UpdateRequest updateRequest = new UpdateRequest(appConfig.getEsIndexVideoName(),videoInfo.getVideoId());
            updateRequest.doc(dataMap);
            restHighLevelClient.update(updateRequest, RequestOptions.DEFAULT);
        }catch (Exception e){
            log.error("更新es异常",e);
            throw new BusinessException("更新es异常");
        }
    }

    public void updateDocCount(String videoId,String  fieldName ,Integer count){
        if (!isEsAvailable()) {
            log.debug("Elasticsearch不可用，跳过文档计数更新");
            return;
        }
        
        try {
            UpdateRequest updateRequest = new UpdateRequest(appConfig.getEsIndexVideoName(),videoId);
            Script script = new Script(ScriptType.INLINE, "painless",
                    "ctx._source." + fieldName + " += params.count",
                    Collections.singletonMap("count", count));
            updateRequest.script(script);
            restHighLevelClient.update(updateRequest, RequestOptions.DEFAULT);
        } catch (Exception e) {
            log.error("更新数量到es异常",e);
            // 不抛出异常，允许应用在ES不可用时继续运行
        }
    }

    public void delDoc(String videoId){
        if (!isEsAvailable()) {
            log.debug("Elasticsearch不可用，跳过文档删除");
            return;
        }
        
        try {
            DeleteRequest deleteRequest = new DeleteRequest(appConfig.getEsIndexVideoName(),videoId);
            restHighLevelClient.delete(deleteRequest, RequestOptions.DEFAULT);
        } catch (Exception e) {
            log.error("删除es异常",e);
            // 不抛出异常，允许应用在ES不可用时继续运行
        }
    }

    public PaginationResultVO<VideoInfo> search(Boolean highLight,String keyword,Integer orderType,Integer pageNo,Integer pageSize){
        if (!isEsAvailable()) {
            log.warn("Elasticsearch不可用，返回空结果");
            // ES不可用时返回空结果
            return new PaginationResultVO<>(0, pageSize != null ? pageSize : PageSize.SIZE20.getSize(), 
                                          pageNo != null ? pageNo : Constants.ONE, 0, new ArrayList<>());
        }
        
        try {
            SearchOrderTypeEnum searchOrderTypeEnum = SearchOrderTypeEnum.getByType(orderType);

            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
            searchSourceBuilder.query(QueryBuilders.multiMatchQuery(keyword,"videoName","tags"));
            //高亮
            if (highLight){
                HighlightBuilder highlightBuilder = new HighlightBuilder();
                highlightBuilder.field("videoName");
                highlightBuilder.preTags("<span class='highlight'>");
                highlightBuilder.postTags("</span>");
                searchSourceBuilder.highlighter(highlightBuilder);
            }
            //排序
            searchSourceBuilder.sort("_score", SortOrder.ASC);
            if(orderType!= null){
                searchSourceBuilder.sort(searchOrderTypeEnum.getField(), SortOrder.DESC);
            }

            pageNo = pageNo == null ? Constants.ONE : pageNo;
            pageSize = pageSize == null ? PageSize.SIZE20.getSize() : pageSize;
            searchSourceBuilder.size(pageSize);
            searchSourceBuilder.from((pageNo - 1) * pageSize);
            SearchRequest searchRequest = new SearchRequest(appConfig.getEsIndexVideoName());
            searchRequest.source(searchSourceBuilder);

            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

            SearchHits hits = searchResponse.getHits();
            Integer totalCount = (int) hits.getTotalHits().value;

            List<VideoInfo> videoInfoList = new ArrayList<>();

            List<String> userIdList = new ArrayList<>();
            for (SearchHit hit : hits.getHits()) {
                VideoInfo videoInfo =  JsonUtils.convertJson2Obj(hit.getSourceAsString(),VideoInfo.class);
                if (hit.getHighlightFields().get("videoName")!= null){
                    videoInfo.setVideoName(hit.getHighlightFields().get("videoName").fragments()[0].string());
                }
                videoInfoList.add(videoInfo);
                userIdList.add(videoInfo.getUserId());
            }

            SerInfoQuery serInfoQuery = new SerInfoQuery();
            serInfoQuery.setUserIdList(userIdList);
            List<SerInfo> serInfoList = serInfoMapper.selectList(serInfoQuery);
            Map<String,SerInfo> serInfoMap = serInfoList.stream().collect(Collectors.toMap(item->item.getUserId(), Function.identity(),(data1,data2) -> data2));
            videoInfoList.forEach(item->{


                SerInfo serInfo = serInfoMap.get(item.getUserId());
                item.setNickName(serInfo==null?"":serInfo.getNickName());
            });

            SimplePage simplePage = new SimplePage(pageNo,totalCount,pageSize);
            PaginationResultVO<VideoInfo> paginationResultVO = new PaginationResultVO<>(totalCount, simplePage.getPageSize(),simplePage.getPageNo(), simplePage.getPageTotal(), videoInfoList);
            return paginationResultVO;


        }catch (Exception e){
            log.error("查询视频到es失败",e);
            // ES查询失败时返回空结果而不是抛异常
            return new PaginationResultVO<>(0, pageSize != null ? pageSize : PageSize.SIZE20.getSize(), 
                                          pageNo != null ? pageNo : Constants.ONE, 0, new ArrayList<>());
        }





    }


}
