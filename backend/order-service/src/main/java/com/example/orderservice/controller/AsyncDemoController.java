package com.example.orderservice.controller;

import com.example.orderservice.dto.EmailMessage;
import com.example.orderservice.messaging.EmailProducer;
import com.example.orderservice.service.EmailService;
import org.springframework.web.bind.annotation.*;

/** Controller mô phỏng cho Lab 4 (Câu A và Câu C). */
@RestController
@RequestMapping("/api/demo")
public class AsyncDemoController {

    private final EmailService emailService;
    private final EmailProducer emailProducer;

    public AsyncDemoController(EmailService emailService, EmailProducer emailProducer) {
        this.emailService = emailService;
        this.emailProducer = emailProducer;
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

    // Câu C: gửi Message dạng String qua RabbitMQ
    @PostMapping("/order")
    public String createOrder() throws InterruptedException {
        System.out.println("Bắt đầu đặt hàng");
        System.out.println("Request Thread: " + Thread.currentThread().getName());
        Thread.sleep(1000); // mô phỏng xử lý đơn hàng
        System.out.println("Lưu đơn hàng thành công");
        emailProducer.sendMessage("Gửi Email xác nhận đơn hàng");
        System.out.println("Trả Response cho Client");
        return "Đặt hàng thành công";
    }

    // Câu C (mục 14): nhận JSON từ Client rồi gửi qua RabbitMQ
    @PostMapping("/order-json")
    public String createOrderJson(@RequestBody EmailMessage request) throws InterruptedException {
        System.out.println("Bắt đầu đặt hàng (JSON)");
        Thread.sleep(1000);
        System.out.println("Lưu đơn hàng thành công");
        emailProducer.sendMessage(request);
        System.out.println("Trả Response cho Client");
        return "Đặt hàng thành công";
    }
}
