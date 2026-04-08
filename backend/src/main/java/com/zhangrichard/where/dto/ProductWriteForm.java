package com.zhangrichard.where.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 管理端创建/更新产品时的 multipart 表单字段（封面为单独 part {@code cover}）。
 */
@Getter
@Setter
public class ProductWriteForm {

    private Long categoryId;
    private String name;
    private String description;
    private String productType;
    private String status;
    private String url;
    /** 表单可为空串，由控制器解析为 {@link Integer} */
    private String sortOrder;
    /** 编辑时若仅清除封面、不上传新图，传 {@code true} */
    private Boolean removeCover;
}
