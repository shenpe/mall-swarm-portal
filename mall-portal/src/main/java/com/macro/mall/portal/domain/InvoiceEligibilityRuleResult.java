package com.macro.mall.portal.domain;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

/**
 * 发票申请资格规则计算结果（IF-002 响应 DTO）
 * 字段与 mall-demo 侧 InvoiceEligibilityRuleResult 对齐，用于反序列化 Feign 响应
 */
public class InvoiceEligibilityRuleResult implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "是否可申请发票")
    private Boolean eligible;

    @Schema(description = "原因编码，如 ELIGIBLE/EXPIRED/UNPAID/UNSUPPORTED_STATUS")
    private String reasonCode;

    @Schema(description = "原因说明")
    private String reasonMessage;

    @Schema(description = "申请截止时间 yyyy-MM-dd HH:mm:ss，不适用时为 null")
    private String deadline;

    public Boolean getEligible() {
        return eligible;
    }

    public void setEligible(Boolean eligible) {
        this.eligible = eligible;
    }

    public String getReasonCode() {
        return reasonCode;
    }

    public void setReasonCode(String reasonCode) {
        this.reasonCode = reasonCode;
    }

    public String getReasonMessage() {
        return reasonMessage;
    }

    public void setReasonMessage(String reasonMessage) {
        this.reasonMessage = reasonMessage;
    }

    public String getDeadline() {
        return deadline;
    }

    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }
}
