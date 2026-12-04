package com.example.orderservice.controller;

import com.example.orderservice.service.EmailService;
import org.springframework.web.bind.annotation.*;

/** Controller mô phỏng cho Lab 4 (Câu A và Câu C). */
@RestController
@RequestMapping("/api/demo")
public class AsyncDemoController {

    private final EmailService emailService;

    public AsyncDemoController(EmailService emailService) {
        this.emailService = emailService;
    }

    // Câu A: gọi trực tiếp EmailService (đồng bộ ~6s; bật @Async trong EmailService thì ~1s)
    @PostMapping("/order-direct")
    public String createOrderDirect() throws InterruptedException {
        System.out.println("Bắt đầu đặt hàng");
        System.out.println("Request Thread: " + Thread.currentThread().getName());
        Thread.sleep(1000); // mô phỏng xử lý đơn hàng
        System.out.println("Lưu đơn hàng thành công");
        emailService.sendEmail();
        System.out.println("Trả Response cho Client");
        return "Đặt hàng thành công";
    }

   
}
