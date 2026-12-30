package com.macro.mall.portal.domain;

import lombok.Data;

/**
 * 订单发票申请资格查询结果（返回给前台会员）
 */
@Data
public class InvoiceEligibilityResult {
    /**
     * 是否可申请发票
     */
    private Boolean eligible;
    /**
     * 原因编码，如 ELIGIBLE/EXPIRED/UNPAID/UNSUPPORTED_STATUS
     */
    private String reasonCode;
    /**
     * 原因说明
     */
    private String reasonMessage;
    /**
     * 申请截止时间，格式 yyyy-MM-dd HH:mm:ss，不适用时为 null
     */
    private String deadline;
}
