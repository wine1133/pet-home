package com.pethome.controller;

import com.pethome.common.ApiResponse;
import com.pethome.service.PetHomeService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {
    private final PetHomeService service;
    public UserController(PetHomeService service) { this.service = service; }
    private Long uid(HttpServletRequest req) { return Long.valueOf(String.valueOf(req.getAttribute("uid"))); }
    @GetMapping("/profile") public ApiResponse<Object> profile(HttpServletRequest req) { return ApiResponse.ok(service.profile(uid(req), "USER")); }
    @PutMapping("/profile") public ApiResponse<Object> updateProfile(@RequestBody Map<String,Object> body, HttpServletRequest req) { return ApiResponse.ok("资料已更新", service.updateProfile(uid(req), body)); }
    @PostMapping("/recharge") public ApiResponse<Object> recharge(@RequestBody Map<String,Object> body, HttpServletRequest req) { return ApiResponse.ok("充值成功", service.recharge(uid(req), new BigDecimal(String.valueOf(body.get("amount"))))); }

    @GetMapping("/adoptions") public ApiResponse<Object> adoptions(HttpServletRequest req) { return ApiResponse.ok(service.listAdoptions(uid(req), null)); }
    @PostMapping("/adoptions") public ApiResponse<Void> adopt(@RequestBody Map<String,Object> body, HttpServletRequest req) {
        service.adopt(uid(req), Long.valueOf(String.valueOf(body.get("petId"))), body.get("reason") == null ? "" : String.valueOf(body.get("reason"))); return ApiResponse.ok("领养申请已提交", null);
    }
    @PostMapping("/adoptions/{id}/return") public ApiResponse<Void> returnPet(@PathVariable Long id, HttpServletRequest req) { service.returnAdoption(id, uid(req)); return ApiResponse.ok("已归还平台", null); }

    @GetMapping("/fosterings") public ApiResponse<Object> fosterings(HttpServletRequest req) { return ApiResponse.ok(service.listFosterings(uid(req), null)); }
    @PostMapping("/fosterings") public ApiResponse<Void> foster(@RequestBody Map<String,Object> body, HttpServletRequest req) { service.createFostering(uid(req), body); return ApiResponse.ok("寄养申请已提交", null); }
    @PostMapping("/fosterings/{id}/cancel") public ApiResponse<Void> cancel(@PathVariable Long id, HttpServletRequest req) { service.cancelFostering(id, uid(req), false); return ApiResponse.ok("已取消", null); }

    @GetMapping("/orders") public ApiResponse<Object> orders(HttpServletRequest req) { return ApiResponse.ok(service.listOrders(uid(req), null)); }
    @PostMapping("/orders") public ApiResponse<Object> createOrder(@RequestBody Map<String,Object> body, HttpServletRequest req) { return ApiResponse.ok("下单成功", service.createOrder(uid(req), body)); }
    @PostMapping("/orders/{id}/receive") public ApiResponse<Void> receive(@PathVariable Long id, HttpServletRequest req) { service.receiveOrder(id, uid(req)); return ApiResponse.ok("已确认收货", null); }

    @GetMapping("/stray-reports") public ApiResponse<Object> stray(HttpServletRequest req) { return ApiResponse.ok(service.listStray(uid(req), null)); }
    @PostMapping("/stray-reports") public ApiResponse<Void> createStray(@RequestBody Map<String,Object> body, HttpServletRequest req) { service.createStray(uid(req), body); return ApiResponse.ok("上报成功", null); }
}
