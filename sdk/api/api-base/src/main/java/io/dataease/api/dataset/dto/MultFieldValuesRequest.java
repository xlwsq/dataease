package io.dataease.api.dataset.dto;


import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Data
public class MultFieldValuesRequest {
    List<Long> fieldIds = new ArrayList<>();
    Long userId = null;

    private DeSortDTO sort;
    private Integer resultMode = 0;
    private Map<String, Object> requestParams;
}
