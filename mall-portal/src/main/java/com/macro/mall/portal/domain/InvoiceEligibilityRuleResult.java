package com.macro.mall.portal.domain;

import lombok.Data;

/**
 * 发票申请资格规则计算结果（mall-demo 规则接口返回）
 * 字段与 mall-demo 侧 InvoiceEligibilityRuleResult 保持一致
 */
@Data
public class InvoiceEligibilityRuleResult {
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
