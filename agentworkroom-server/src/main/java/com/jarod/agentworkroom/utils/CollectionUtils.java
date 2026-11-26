package com.jarod.agentworkroom.utils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.json.JSONUtil;


public class CollectionUtils {
	public static final Map<String,String> toMapString(String source) {
		if (StringUtils.isBlank(source)) {
			return null;
		}
		return toMapString(JSONUtil.toBean(source, Map.class));
	}
	public static final Map<String,String> toMapString(Map<?,?> source) {
		if (source == null) {
	        return null;
	    }
	    return source.entrySet().stream()
	            .collect(Collectors.toMap(
	                    entry -> entry.getKey() == null ? null : entry.getKey().toString(),
	                    entry -> entry.getValue() == null ? null : entry.getValue().toString(),
	                    (oldVal, newVal) -> newVal
	            ));
	}
	public static final List<String> toList(String str) {
		if (StringUtils.isBlank(str)) {
			return null;
		}
		return ListUtil.of(str.split(","));
	}
}
