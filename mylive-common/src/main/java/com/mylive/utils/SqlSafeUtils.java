package com.mylive.utils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class SqlSafeUtils {

    private static final Set<String> ALLOWED_VIDEO_INFO_SORT_FIELDS = new HashSet<>(Arrays.asList(
            "create_time", "create_time desc", "create_time asc",
            "last_update_time", "last_update_time desc", "last_update_time asc",
            "play_count", "play_count desc", "play_count asc",
            "like_count", "like_count desc", "like_count asc",
            "comment_count", "comment_count desc", "comment_count asc",
            "coin_count", "coin_count desc", "coin_count asc",
            "collect_count", "collect_count desc", "collect_count asc",
            "danum_count", "danum_count desc", "danum_count asc",
            "last_play_time", "last_play_time desc", "last_play_time asc"
    ));

    private static final Set<String> ALLOWED_VIDEO_COMMENT_SORT_FIELDS = new HashSet<>(Arrays.asList(
            "post_time", "post_time desc", "post_time asc",
            "like_count", "like_count desc", "like_count asc"
    ));

    public static String validateOrderBy(String orderBy, String tableName) {
        if (orderBy == null || orderBy.trim().isEmpty()) {
            return null;
        }

        Set<String> allowedFields;
        switch (tableName) {
            case "video_info":
                allowedFields = ALLOWED_VIDEO_INFO_SORT_FIELDS;
                break;
            case "video_comment":
                allowedFields = ALLOWED_VIDEO_COMMENT_SORT_FIELDS;
                break;
            default:
                throw new IllegalArgumentException("不支持的表名: " + tableName);
        }

        String normalizedOrderBy = orderBy.trim().toLowerCase();
        if (!allowedFields.contains(normalizedOrderBy)) {
            throw new IllegalArgumentException("不支持的排序字段: " + orderBy);
        }

        return normalizedOrderBy;
    }

    public static boolean isSafeOrderBy(String orderBy, String tableName) {
        try {
            validateOrderBy(orderBy, tableName);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
