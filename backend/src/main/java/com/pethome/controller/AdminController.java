package com.pethome.controller;

import com.pethome.common.ApiResponse;
import com.pethome.service.PetHomeService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final PetHomeService service;
    public AdminController(PetHomeService service) { this.service = service; }
    @GetMapping("/dashboard") public ApiResponse<Object> dashboard() { return ApiResponse.ok(service.dashboard()); }

    @GetMapping("/admins") public ApiResponse<Object> admins(@RequestParam(required=false) String keyword) { return ApiResponse.ok(service.listAdmins(keyword)); }
    @PostMapping("/admins") public ApiResponse<Void> saveAdmin(@RequestBody Map<String,Object> body) { service.saveAdmin(body); return ApiResponse.ok("已保存", null); }
    @DeleteMapping("/admins/{id}") public ApiResponse<Void> deleteAdmin(@PathVariable Long id) { service.deleteAdmin(id); return ApiResponse.ok("已删除", null); }

    @GetMapping("/users") public ApiResponse<Object> users(@RequestParam(required=false) String keyword) { return ApiResponse.ok(service.listUsers(keyword)); }
    @PostMapping("/users") public ApiResponse<Void> saveUser(@RequestBody Map<String,Object> body) { service.saveUser(body); return ApiResponse.ok("已保存", null); }
    @DeleteMapping("/users/{id}") public ApiResponse<Void> deleteUser(@PathVariable Long id) { service.deleteUser(id); return ApiResponse.ok("已删除", null); }

    @GetMapping("/pets") public ApiResponse<Object> pets(@RequestParam(required=false) String keyword, @RequestParam(required=false) String status) { return ApiResponse.ok(service.listPets(keyword, status)); }
    @PostMapping("/pets") public ApiResponse<Void> savePet(@RequestBody Map<String,Object> body) { service.savePet(body); return ApiResponse.ok("已保存", null); }
    @DeleteMapping("/pets/{id}") public ApiResponse<Void> deletePet(@PathVariable Long id) { service.deletePet(id); return ApiResponse.ok("已删除", null); }

    @GetMapping("/rooms") public ApiResponse<Object> rooms(@RequestParam(required=false) String status) { return ApiResponse.ok(service.listRooms(status)); }
    @PostMapping("/rooms") public ApiResponse<Void> saveRoom(@RequestBody Map<String,Object> body) { service.saveRoom(body); return ApiResponse.ok("已保存", null); }
    @DeleteMapping("/rooms/{id}") public ApiResponse<Void> deleteRoom(@PathVariable Long id) { service.deleteRoom(id); return ApiResponse.ok("已删除", null); }

    @GetMapping("/adoptions") public ApiResponse<Object> adoptions(@RequestParam(required=false) String status) { return ApiResponse.ok(service.listAdoptions(null, status)); }
    @PostMapping("/adoptions/{id}/audit") public ApiResponse<Void> audit(@PathVariable Long id, @RequestBody Map<String,Object> body) {
        boolean approved = Boolean.TRUE.equals(body.get("approved")) || "true".equalsIgnoreCase(String.valueOf(body.get("approved")));
        service.auditAdoption(id, approved, body.get("remark") == null ? "" : String.valueOf(body.get("remark"))); return ApiResponse.ok("已审核", null);
    }

    @GetMapping("/fosterings") public ApiResponse<Object> fosterings(@RequestParam(required=false) String status) { return ApiResponse.ok(service.listFosterings(null, status)); }
    @PostMapping("/fosterings/{id}/assign") public ApiResponse<Void> assign(@PathVariable Long id, @RequestBody Map<String,Object> body) { service.assignRoom(id, Long.valueOf(String.valueOf(body.get("roomId")))); return ApiResponse.ok("已分配房间", null); }
    @PostMapping("/fosterings/{id}/complete") public ApiResponse<Void> complete(@PathVariable Long id) { service.completeFostering(id); return ApiResponse.ok("寄养已结束，房间已释放", null); }
    @PostMapping("/fosterings/{id}/cancel") public ApiResponse<Void> cancel(@PathVariable Long id) { service.cancelFostering(id, null, true); return ApiResponse.ok("已取消", null); }

    @GetMapping("/products") public ApiResponse<Object> products(@RequestParam(required=false) String keyword, @RequestParam(required=false) String status) { return ApiResponse.ok(service.listProducts(keyword, status)); }
    @PostMapping("/products") public ApiResponse<Void> saveProduct(@RequestBody Map<String,Object> body) { service.saveProduct(body); return ApiResponse.ok("已保存", null); }
    @DeleteMapping("/products/{id}") public ApiResponse<Void> deleteProduct(@PathVariable Long id) { service.deleteProduct(id); return ApiResponse.ok("已删除", null); }

    @GetMapping("/orders") public ApiResponse<Object> orders(@RequestParam(required=false) String status) { return ApiResponse.ok(service.listOrders(null, status)); }
    @PostMapping("/orders/{id}/ship") public ApiResponse<Void> ship(@PathVariable Long id) { service.shipOrder(id); return ApiResponse.ok("已发货", null); }

    @GetMapping("/stray-reports") public ApiResponse<Object> stray(@RequestParam(required=false) String status) { return ApiResponse.ok(service.listStray(null, status)); }
    @PostMapping("/stray-reports/{id}/process") public ApiResponse<Void> process(@PathVariable Long id, @RequestBody Map<String,Object> body) { service.processStray(id, body); return ApiResponse.ok("已处理", null); }

    @GetMapping("/announcements") public ApiResponse<Object> announcements() { return ApiResponse.ok(service.listAnnouncements(null)); }
    @PostMapping("/announcements") public ApiResponse<Void> saveAnnouncement(@RequestBody Map<String,Object> body) { service.saveAnnouncement(body); return ApiResponse.ok("已保存", null); }
    @DeleteMapping("/announcements/{id}") public ApiResponse<Void> deleteAnnouncement(@PathVariable Long id) { service.deleteAnnouncement(id); return ApiResponse.ok("已删除", null); }
}
