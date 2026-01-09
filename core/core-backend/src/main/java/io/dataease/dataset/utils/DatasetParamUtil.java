package io.dataease.dataset.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import io.dataease.api.dataset.dto.EnumValueRequest;
import io.dataease.api.dataset.dto.MultFieldValuesRequest;
import io.dataease.api.dataset.union.DatasetGroupInfoDTO;
import io.dataease.api.dataset.union.UnionDTO;
import io.dataease.extensions.datasource.dto.DatasetTableDTO;
import io.dataease.extensions.datasource.dto.DatasetTableFieldDTO;
import io.dataease.extensions.view.dto.ChartExtFilterDTO;
import io.dataease.extensions.view.dto.ChartExtRequest;
import io.dataease.extensions.view.dto.ChartViewDTO;
import io.dataease.extensions.view.dto.SqlVariableDetails;
import io.dataease.utils.JsonUtil;
import jakarta.servlet.http.Cookie;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.*;

public class DatasetParamUtil {
    public static ChartExtRequest getChartExtRequest(EnumValueRequest enumValueRequest, DatasetTableFieldDTO field) {
        return getRequest(enumValueRequest.getRequestParams(), field.getDatasetTableId());
    }
    public static ChartExtRequest getChartExtRequest(MultFieldValuesRequest multFieldValuesRequest, DatasetTableFieldDTO field) {
        return getRequest(multFieldValuesRequest.getRequestParams(), field.getDatasetTableId());
    }

    public static ChartExtRequest getChartExtRequest(ChartViewDTO chartViewDTO, DatasetTableDTO field) {
        return getRequest(chartViewDTO.getRequestParams(), field.getId());
    }

    private static ChartExtRequest getRequest(Map<String, Object> map, Long field){
        ChartExtRequest request = new ChartExtRequest();
        request.setWebParamsFilters(new ArrayList<>());
        for (String key : map.keySet()) {
            ChartExtFilterDTO filter = new ChartExtFilterDTO();
            filter.setFilterType(4);
            List<SqlVariableDetails> parameters = new ArrayList<>();
            SqlVariableDetails parameter = new SqlVariableDetails();
            parameter.setDatasetTableId(field);
            parameter.setVariableName(key);
            parameters.add(parameter);

            filter.setValue(Arrays.asList(new String[]{map.get(key).toString()}));
            filter.setOperator("=");
            filter.setParameters(parameters);
            request.getWebParamsFilters().add(filter);
        }
        return request;
    }

    public static void buildHttpParam(MultFieldValuesRequest multFieldValuesRequest){
        if(multFieldValuesRequest.getRequestParams() == null){
            multFieldValuesRequest.setRequestParams(new HashMap<>());
        }
        build(multFieldValuesRequest.getRequestParams());
    }

    public static void buildHttpParam(ChartViewDTO chartViewDTO){
        if(chartViewDTO.getRequestParams() == null){
            chartViewDTO.setRequestParams(new HashMap<>());
        }
        build(chartViewDTO.getRequestParams());
    }

    public static void buildHttpParam(EnumValueRequest enumValueRequest){
        if(enumValueRequest.getRequestParams() == null){
            enumValueRequest.setRequestParams(new HashMap<>());
        }
        build(enumValueRequest.getRequestParams());
    }

    private static void build(Map<String, Object> map){
        // 组装参数
        ServletRequestAttributes attributes = (ServletRequestAttributes)
                RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            for (String paraKey : attributes.getRequest().getParameterMap().keySet()) {
                map.put(paraKey, attributes.getRequest().getParameter(paraKey));
            }
        }
        // cookie 参数遍历所有cookie
        if(attributes.getRequest().getCookies() != null){
            for (Cookie cookieName : attributes.getRequest().getCookies()) {
                map.put(cookieName.getName(), cookieName.getValue());
            }
        }
        attributes.getRequest().getHeaderNames().asIterator().forEachRemaining(headerName -> {
            map.put(headerName, attributes.getRequest().getHeader(headerName));
        });
    }

    /**
     * 自定义参数检查
     */
    public static void paraMergeCheck(DatasetGroupInfoDTO table,
                                      List<SqlVariableDetails> sqlVariables,
                                      List<ChartExtFilterDTO> fields,
                                      ChartViewDTO view){
        List<UnionDTO> union = table.getUnion();
        if (ObjectUtils.isEmpty(union)) {
            return;
        }

        List<ChartExtFilterDTO> filters = new ArrayList<>();
        for (SqlVariableDetails defaultsSqlVariableDetail : sqlVariables) {
            boolean boo = false;
            // 匹配前端请求参数已自定义SQL重复的字段ID
            ChartExtFilterDTO fieldTemp = null;
            // 遍历前端请求字段参数
            for (ChartExtFilterDTO field : fields) {
                if(!field.getIsTree()){
                    continue;
                }
                for (DatasetTableFieldDTO datasetTableFieldDTO : field.getDatasetTableFieldList()) {
                    if(datasetTableFieldDTO.getName().equals(defaultsSqlVariableDetail.getVariableName())){
                        boo = true;
                        fieldTemp = field;
                        break;
                    }
                }
                if(boo){
                    break;
                }
            }
            if(boo){
                boolean ieExist = false;
                for (ChartExtFilterDTO chartExtFilterDTO : view.getChartExtRequest().getFilter()) {
                    if(!fieldTemp.getFieldId().equals(chartExtFilterDTO.getFieldId())){
                        filters.add(chartExtFilterDTO);
                    }
                    if(defaultsSqlVariableDetail.getId().equals(chartExtFilterDTO.getFieldId())){
                        ieExist = true;
                    }
                }
                if(!ieExist){
                    ChartExtFilterDTO filter = new ChartExtFilterDTO();
                    filter.setValue(fieldTemp.getValue());
                    filter.setOperator(fieldTemp.getOperator());
                    filter.setFieldId(defaultsSqlVariableDetail.getId());
                    filter.setParameters(Arrays.asList(defaultsSqlVariableDetail));
                    filters.add(filter);
                }
                view.getChartExtRequest().setFilter(filters);
            }
        }
    }
}
