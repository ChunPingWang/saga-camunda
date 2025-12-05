package com.example.sales.contract;

import com.example.common.domain.Money;
import com.example.sales.application.service.OrderService;
import com.example.sales.domain.model.Order;
import com.example.sales.infrastructure.api.OrderController;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 訂單 API 契約測試.
 * 驗證 API 符合 OpenAPI 規格定義。
 */
@WebMvcTest(OrderController.class)
class OrderApiContractTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @MockBean
    private RuntimeService runtimeService;

    @Test
    @DisplayName("POST /api/v1/orders 應接受有效的訂單請求")
    void createOrder_withValidRequest_shouldReturn202() throws Exception {
        // Given
        String requestBody = """
            {
                "customerId": "CUST-001",
                "productId": "IPHONE-17",
                "quantity": 1
            }
            """;

        Order mockOrder = Order.create(
            "CUST-001", "IPHONE-17", "iPhone 17", 1, Money.twd(35000)
        );
        when(orderService.createOrder(anyString(), anyString(), anyString(), any(Integer.class), any(Money.class)))
            .thenReturn(mockOrder);

        ProcessInstance mockProcess = mock(ProcessInstance.class);
        when(mockProcess.getProcessInstanceId()).thenReturn("test-process-id");
        when(runtimeService.startProcessInstanceByKey(anyString(), anyString(), anyMap()))
            .thenReturn(mockProcess);

        // When/Then
        mockMvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isAccepted());
    }

    @Test
    @DisplayName("POST /api/v1/orders 缺少必要欄位時應返回 400")
    void createOrder_withMissingFields_shouldReturn400() throws Exception {
        // Given
        String requestBody = """
            {
                "customerId": "CUST-001"
            }
            """;

        // When/Then
        mockMvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/orders 數量為 0 時應返回 400")
    void createOrder_withZeroQuantity_shouldReturn400() throws Exception {
        // Given
        String requestBody = """
            {
                "customerId": "CUST-001",
                "productId": "IPHONE-17",
                "quantity": 0
            }
            """;

        // When/Then
        mockMvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest());
    }
}
