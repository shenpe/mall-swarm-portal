package com.macro.mall.portal.service;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.common.exception.ApiException;
import com.macro.mall.mapper.OmsOrderMapper;
import com.macro.mall.model.OmsOrder;
import com.macro.mall.model.UmsMember;
import com.macro.mall.portal.domain.InvoiceEligibilityResult;
import com.macro.mall.portal.domain.InvoiceEligibilityRuleRequest;
import com.macro.mall.portal.domain.InvoiceEligibilityRuleResult;
import com.macro.mall.portal.service.impl.OmsPortalOrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 发票申请资格查询 Service 层测试（N-004）
 * 覆盖 RQ-003 规则服务异常快速失败与 RQ-004 订单归属校验，并校验 IF-002 请求字段契约。
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class InvoiceEligibilityServiceTest {

    private static final String SERVICE_UNAVAILABLE_MSG = "发票资格服务暂不可用";
    private static final String ORDER_NOT_ACCESSIBLE_MSG = "订单不存在或无权访问";

    @Mock
    private UmsMemberService memberService;

    @Mock
    private OmsOrderMapper orderMapper;

    @Mock
    private InvoiceEligibilityFeignClient invoiceEligibilityFeignClient;

    @InjectMocks
    private OmsPortalOrderServiceImpl portalOrderService;

    private UmsMember currentMember;

    @BeforeEach
    public void setUp() {
        currentMember = new UmsMember();
        currentMember.setId(100L);
        when(memberService.getCurrentMember()).thenReturn(currentMember);
    }

    private OmsOrder buildOrder(Long memberId, Integer status, Date paymentTime) {
        OmsOrder order = new OmsOrder();
        order.setId(1L);
        order.setMemberId(memberId);
        order.setStatus(status);
        order.setPaymentTime(paymentTime);
        return order;
    }

    private CommonResult<InvoiceEligibilityRuleResult> successResult(Boolean eligible, String reasonCode,
                                                                     String reasonMessage, String deadline) {
        InvoiceEligibilityRuleResult data = new InvoiceEligibilityRuleResult();
        data.setEligible(eligible);
        data.setReasonCode(reasonCode);
        data.setReasonMessage(reasonMessage);
        data.setDeadline(deadline);
        return CommonResult.success(data);
    }

    @Test
    public void testEligibleResultMappedFromRuleService() {
        when(orderMapper.selectByPrimaryKey(1L)).thenReturn(buildOrder(100L, 1, new Date()));
        when(invoiceEligibilityFeignClient.checkEligibility(any(InvoiceEligibilityRuleRequest.class)))
                .thenReturn(successResult(true, "ELIGIBLE", "可申请发票", "2026-01-30 23:59:59"));

        InvoiceEligibilityResult result = portalOrderService.getInvoiceEligibility(1L);

        assertNotNull(result);
        assertTrue(result.getEligible());
        assertEquals("ELIGIBLE", result.getReasonCode());
        assertEquals("可申请发票", result.getReasonMessage());
        assertEquals("2026-01-30 23:59:59", result.getDeadline());
    }

    @Test
    public void testRuleRequestContractFields() {
        Date paymentTime = new Date();
        when(orderMapper.selectByPrimaryKey(1L)).thenReturn(buildOrder(100L, 2, paymentTime));
        when(invoiceEligibilityFeignClient.checkEligibility(any(InvoiceEligibilityRuleRequest.class)))
                .thenReturn(successResult(false, "EXPIRED", "已超过发票申请期限", "2026-01-30 23:59:59"));

        portalOrderService.getInvoiceEligibility(1L);

        ArgumentCaptor<InvoiceEligibilityRuleRequest> captor =
                ArgumentCaptor.forClass(InvoiceEligibilityRuleRequest.class);
        verify(invoiceEligibilityFeignClient).checkEligibility(captor.capture());
        InvoiceEligibilityRuleRequest request = captor.getValue();
        assertEquals(Integer.valueOf(2), request.getOrderStatus());
        assertNotNull(request.getPaymentTime());
        assertTrue(request.getPaymentTime().matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"),
                "paymentTime 需符合 yyyy-MM-dd HH:mm:ss 契约格式");
    }

    @Test
    public void testFeignExceptionFailsFast() {
        when(orderMapper.selectByPrimaryKey(1L)).thenReturn(buildOrder(100L, 1, new Date()));
        when(invoiceEligibilityFeignClient.checkEligibility(any(InvoiceEligibilityRuleRequest.class)))
                .thenThrow(new RuntimeException("Connection refused"));

        ApiException ex = assertThrows(ApiException.class,
                () -> portalOrderService.getInvoiceEligibility(1L));
        assertEquals(SERVICE_UNAVAILABLE_MSG, ex.getMessage());
    }

    @Test
    public void testFeignTimeoutFailsFast() {
        when(orderMapper.selectByPrimaryKey(1L)).thenReturn(buildOrder(100L, 1, new Date()));
        when(invoiceEligibilityFeignClient.checkEligibility(any(InvoiceEligibilityRuleRequest.class)))
                .thenThrow(new RuntimeException("Read timed out"));

        ApiException ex = assertThrows(ApiException.class,
                () -> portalOrderService.getInvoiceEligibility(1L));
        assertEquals(SERVICE_UNAVAILABLE_MSG, ex.getMessage());
    }

    @Test
    public void testNullResponseFailsFast() {
        when(orderMapper.selectByPrimaryKey(1L)).thenReturn(buildOrder(100L, 1, new Date()));
        when(invoiceEligibilityFeignClient.checkEligibility(any(InvoiceEligibilityRuleRequest.class)))
                .thenReturn(null);

        ApiException ex = assertThrows(ApiException.class,
                () -> portalOrderService.getInvoiceEligibility(1L));
        assertEquals(SERVICE_UNAVAILABLE_MSG, ex.getMessage());
    }

    @Test
    public void testNonSuccessCodeFailsFast() {
        when(orderMapper.selectByPrimaryKey(1L)).thenReturn(buildOrder(100L, 1, new Date()));
        when(invoiceEligibilityFeignClient.checkEligibility(any(InvoiceEligibilityRuleRequest.class)))
                .thenReturn(CommonResult.failed("规则计算失败"));

        ApiException ex = assertThrows(ApiException.class,
                () -> portalOrderService.getInvoiceEligibility(1L));
        assertEquals(SERVICE_UNAVAILABLE_MSG, ex.getMessage());
    }

    @Test
    public void testNullDataFailsFast() {
        when(orderMapper.selectByPrimaryKey(1L)).thenReturn(buildOrder(100L, 1, new Date()));
        when(invoiceEligibilityFeignClient.checkEligibility(any(InvoiceEligibilityRuleRequest.class)))
                .thenReturn(CommonResult.success(null));

        ApiException ex = assertThrows(ApiException.class,
                () -> portalOrderService.getInvoiceEligibility(1L));
        assertEquals(SERVICE_UNAVAILABLE_MSG, ex.getMessage());
    }

    @Test
    public void testIncompleteDataFailsFast() {
        when(orderMapper.selectByPrimaryKey(1L)).thenReturn(buildOrder(100L, 1, new Date()));
        when(invoiceEligibilityFeignClient.checkEligibility(any(InvoiceEligibilityRuleRequest.class)))
                .thenReturn(successResult(null, null, null, null));

        ApiException ex = assertThrows(ApiException.class,
                () -> portalOrderService.getInvoiceEligibility(1L));
        assertEquals(SERVICE_UNAVAILABLE_MSG, ex.getMessage());
    }

    @Test
    public void testOtherMemberOrderRejectedWithoutCallingRuleService() {
        when(orderMapper.selectByPrimaryKey(1L)).thenReturn(buildOrder(999L, 1, new Date()));

        ApiException ex = assertThrows(ApiException.class,
                () -> portalOrderService.getInvoiceEligibility(1L));
        assertEquals(ORDER_NOT_ACCESSIBLE_MSG, ex.getMessage());
        verify(invoiceEligibilityFeignClient, never()).checkEligibility(any(InvoiceEligibilityRuleRequest.class));
    }

    @Test
    public void testNonExistentOrderRejectedWithSameMessage() {
        when(orderMapper.selectByPrimaryKey(1L)).thenReturn(null);

        ApiException ex = assertThrows(ApiException.class,
                () -> portalOrderService.getInvoiceEligibility(1L));
        assertEquals(ORDER_NOT_ACCESSIBLE_MSG, ex.getMessage());
        verify(invoiceEligibilityFeignClient, never()).checkEligibility(any(InvoiceEligibilityRuleRequest.class));
    }

    @Test
    public void testNotEligibleResultIsNotMisjudged() {
        when(orderMapper.selectByPrimaryKey(1L)).thenReturn(buildOrder(100L, 0, null));
        when(invoiceEligibilityFeignClient.checkEligibility(any(InvoiceEligibilityRuleRequest.class)))
                .thenReturn(successResult(false, "UNPAID", "订单未支付或已关闭", null));

        InvoiceEligibilityResult result = portalOrderService.getInvoiceEligibility(1L);

        assertNotNull(result);
        assertFalse(result.getEligible());
        assertEquals("UNPAID", result.getReasonCode());
        assertEquals("订单未支付或已关闭", result.getReasonMessage());
    }
}
