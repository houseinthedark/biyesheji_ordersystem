package org.example.ordersystem.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 分页查询参数
 */
@Data
public class PageQuery implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer page = 1;
    private Integer pageSize = 10;
}
