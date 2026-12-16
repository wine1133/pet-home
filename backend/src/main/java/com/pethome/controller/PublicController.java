package com.pethome.controller;

import com.pethome.common.ApiResponse;
import com.pethome.service.PetHomeService;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class PublicController {
    private final PetHomeService service;
    public PublicController(PetHomeService service) { this.service = service; }
    @GetMapping("/overview") public ApiResponse<Map<String,Object>> overview() {
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("stats", service.dashboard());
        data.put("pets", service.listPets(null, "AVAILABLE"));
        data.put("products", service.listProducts(null, "ON_SALE"));
        data.put("rooms", service.listRooms("FREE"));
        data.put("announcements", service.listAnnouncements("PUBLISHED"));
        return ApiResponse.ok(data);
    }
    @GetMapping("/pets") public ApiResponse<Object> pets(@RequestParam(required=false) String keyword) { return ApiResponse.ok(service.listPets(keyword, "AVAILABLE")); }
    @GetMapping("/products") public ApiResponse<Object> products(@RequestParam(required=false) String keyword) { return ApiResponse.ok(service.listProducts(keyword, "ON_SALE")); }
    @GetMapping("/rooms") public ApiResponse<Object> rooms() { return ApiResponse.ok(service.listRooms(null)); }
    @GetMapping("/announcements") public ApiResponse<Object> announcements() { return ApiResponse.ok(service.listAnnouncements("PUBLISHED")); }
}
