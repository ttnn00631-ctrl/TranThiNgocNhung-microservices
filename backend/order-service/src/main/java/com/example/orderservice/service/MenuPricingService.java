package com.example.orderservice.service;

import com.example.orderservice.client.MenuClient;
import com.example.orderservice.dto.MenuItemResponse;
import com.example.orderservice.dto.MenuItemSizeResponse;
import com.example.orderservice.dto.OrderItemRequest;
import com.example.orderservice.dto.ToppingResponse;
import com.example.orderservice.exception.BadRequestException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Gọi Menu Service để kiểm tra đồ uống còn bán và tính đơn giá thực tế
 * (giá gốc + giá size + giá topping) cho một dòng đồ uống.
 * Dùng chung cho cả đơn hàng và giỏ hàng.
 */
@Service
public class MenuPricingService {

    /** Kết quả sau khi kiểm tra và tính giá một dòng đồ uống. */
    public record PricedLine(
            Long menuItemId,
            String itemName,
            BigDecimal unitPrice,
            String sizeName,
            String toppings,
            int quantity,
            String note
    ) {}

    private final MenuClient menuClient;

    public MenuPricingService(MenuClient menuClient) {
        this.menuClient = menuClient;
    }

    public MenuItemResponse getMenuItem(Long id) {
        return menuClient.getMenuItem(id);
    }

    public PricedLine price(OrderItemRequest request) {
        // 1. Gọi Menu Service lấy thông tin đồ uống
        MenuItemResponse item = menuClient.getMenuItem(request.menuItemId());
        if (item == null) {
            throw new BadRequestException("Không lấy được thông tin đồ uống " + request.menuItemId());
        }

        // 2. Kiểm tra còn bán
        if (!item.available()) {
            throw new BadRequestException("Đồ uống '" + item.name() + "' hiện đang tạm hết");
        }

        BigDecimal unitPrice = item.price();

        // 3. Cộng giá size (nếu khách chọn size)
        String sizeName = null;
        if (request.sizeName() != null && !request.sizeName().isBlank()) {
            String wanted = request.sizeName().trim();
            List<MenuItemSizeResponse> sizes = item.sizes() == null ? List.of() : item.sizes();
            MenuItemSizeResponse size = sizes.stream()
                    .filter(s -> s.sizeName().equalsIgnoreCase(wanted))
                    .findFirst()
                    .orElseThrow(() -> new BadRequestException(
                            "Đồ uống '" + item.name() + "' không có size " + wanted));
            sizeName = size.sizeName();
            unitPrice = unitPrice.add(size.extraPrice());
        }

        // 4. Cộng giá topping (nếu có)
        List<String> toppingNames = new ArrayList<>();
        if (request.toppingIds() != null) {
            for (Long toppingId : request.toppingIds().stream().distinct().toList()) {
                ToppingResponse topping = menuClient.getTopping(toppingId);
                if (topping == null || !topping.available()) {
                    throw new BadRequestException("Topping id = " + toppingId + " hiện không có");
                }
                toppingNames.add(topping.name());
                unitPrice = unitPrice.add(topping.price());
            }
        }
        String toppings = toppingNames.isEmpty() ? null : String.join(", ", toppingNames);

        return new PricedLine(item.id(), item.name(), unitPrice, sizeName, toppings,
                request.quantity(), request.note());
    }
}
