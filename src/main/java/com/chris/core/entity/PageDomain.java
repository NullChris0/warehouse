package com.chris.core.entity;

import cn.hutool.core.convert.Convert;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chris.core.util.ServletUtil;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

@Data
public class PageDomain {

    public static final String PAGE_NUM = "pageNum";
    public static final String PAGE_SIZE = "pageSize";
    public static final String ORDER_BY_COLUMN = "orderByColumn";
    public static final String IS_ASC = "isAsc";

    /**
     * 当前记录起始索引（从1开始）
     */
    private Integer pageNum;

    /**
     * 每页显示记录数
     */
    private Integer pageSize;

    /**
     * 排序列，支持多列排序，使用逗号分隔
     */
    private String orderByColumn;

    /**
     * 排序的方向 (desc或者asc)，支持多个方向，与orderByColumn对应，使用逗号分隔
     */
    private String isAsc = "asc";

    /**
     * 默认分页大小
     */
    private static final int DEFAULT_PAGE_SIZE = 10;

    /**
     * 最大分页大小，防止恶意请求
     */
    private static final int MAX_PAGE_SIZE = 100;

    /**
     * 获取原始的排序SQL
     */
    public String getOrderBy() {
        if (StringUtils.isEmpty(orderByColumn)) {
            return "";
        }
        return orderByColumn + " " + isAsc;
    }

    /**
     * 设置排序方向，支持多种格式
     */
    public void setIsAsc(String isAsc) {
        if (StringUtils.isNotEmpty(isAsc)) {
            // 兼容前端排序类型
            if ("ascending".equals(isAsc)) {
                isAsc = "asc";
            } else if ("descending".equals(isAsc)) {
                isAsc = "desc";
            }
            this.isAsc = isAsc;
        }
    }

    /**
     * 从请求参数构建分页对象
     */
    public static PageDomain buildFromRequest() {
        return getPageDomain();
    }

    /**
     * 获取分页参数信息
     */
    private static PageDomain getPageDomain() {
        PageDomain pageDomain = new PageDomain();
        pageDomain.setPageNum(Convert.toInt(ServletUtil.getParameter(PAGE_NUM), 1));
        // 限制最大分页大小
        int pageSize = Convert.toInt(ServletUtil.getParameter(PAGE_SIZE), DEFAULT_PAGE_SIZE);
        pageDomain.setPageSize(Math.min(pageSize, MAX_PAGE_SIZE));
        pageDomain.setOrderByColumn(ServletUtil.getParameter(ORDER_BY_COLUMN));
        pageDomain.setIsAsc(ServletUtil.getParameter(IS_ASC));
        return pageDomain;
    }

    /**
     * 转换为MyBatis-Plus的Page对象
     *
     * @param <T> 泛型类型
     * @return MyBatis-Plus的Page对象
     */
    public <T> Page<T> toPage() {
        int current = Math.max(pageNum, 1);
        int size = Math.max(pageSize, 1);

        Page<T> page = new Page<>(current, size);

        // 设置排序信息
        if (StringUtils.isNotEmpty(orderByColumn)) {
            String[] columns = orderByColumn.split(",");
            String[] ascs = isAsc.split(",");

            for (int i = 0; i < columns.length; i++) {
                String column = columns[i].trim();
                if (StringUtils.isNotEmpty(column)) {
                    boolean isAscending = i >= ascs.length || "asc".equalsIgnoreCase(ascs[i].trim());
                    OrderItem orderItem = isAscending ? OrderItem.asc(camelToUnderscore(column)) : OrderItem.desc(camelToUnderscore(column));
                    page.addOrder(orderItem);
                }
            }
        }

        return page;
    }

    /**
     * 将驼峰式命名转换为下划线命名，适配数据库字段
     *
     * @param camelStr 驼峰式命名的字符串
     * @return 下划线命名的字符串
     */
    private String camelToUnderscore(String camelStr) {
        if (StringUtils.isEmpty(camelStr)) {
            return camelStr;
        }
        StringBuilder sb = new StringBuilder();
        char[] chars = camelStr.toCharArray();
        for (char c : chars) {
            if (Character.isUpperCase(c)) {
                sb.append("_").append(Character.toLowerCase(c));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

}
