package com.example.orderservice.client;

import com.example.orderservice.dto.MenuItemResponse;
import com.example.orderservice.dto.ToppingResponse;
import com.example.orderservice.exception.ResourceNotFoundException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

/**
 * Gọi API của Menu Service bằng RestClient (giao tiếp đồng bộ).
 * Địa chỉ Menu Service lấy từ application.properties (services.menu.url).
 */
@Component
public class MenuClient {

    private final RestClient restClient;

    public MenuClient(
            ObjectProvider<RestClient.Builder> builderProvider,
            @Value("${services.menu.url}") String url,
            @Value("${services.menu.timeout-ms:5000}") long timeoutMs
    ) {
        // Dùng RestClient.Builder do Spring Boot cấu hình sẵn (nếu có), ngược lại tự tạo mới
        RestClient.Builder builder = builderProvider.getIfAvailable(RestClient::builder);

        // Đặt thời gian chờ để khi Menu Service treo/tắt thì Order Service báo lỗi nhanh
        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofMillis(timeoutMs))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofMillis(timeoutMs));

        this.restClient = builder
                .baseUrl(url)
                .requestFactory(requestFactory)
                .build();
    }

    /** Lấy thông tin đồ uống (tên, giá, trạng thái còn bán, các size). */
    public MenuItemResponse getMenuItem(Long id) {
        try {
            return restClient.get()
                    .uri("/api/menu-items/{id}", id)
                    .retrieve()
                    .body(MenuItemResponse.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Không tìm thấy đồ uống id = " + id + " trong thực đơn");
        }
    }

    /** Lấy thông tin topping. */
    public ToppingResponse getTopping(Long id) {
        try {
            return restClient.get()
                    .uri("/api/toppings/{id}", id)
                    .retrieve()
                    .body(ToppingResponse.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Không tìm thấy topping id = " + id);
        }
    }
}
