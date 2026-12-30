package com.macro.mall.portal.domain;

import lombok.Data;

/**
 * 发票申请资格规则计算请求参数（调用 mall-demo 规则接口）
 * 字段与 mall-demo 侧 InvoiceEligibilityRuleRequest 保持一致
 */
@Data
public class InvoiceEligibilityRuleRequest {
    /**
     * 订单状态：0->待付款；1->待发货；2->已发货；3->已完成；4->已关闭；5->无效订单
     */
    private Integer orderStatus;
    /**
     * 订单支付时间，格式 yyyy-MM-dd HH:mm:ss，可为空
     */
    private String paymentTime;
}
