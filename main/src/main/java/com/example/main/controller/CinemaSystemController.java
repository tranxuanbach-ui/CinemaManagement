package com.example.main.controller;

import com.example.main.dto.ApiResponse;
import com.example.main.dto.CinemaSystemRequest;
import com.example.main.dto.CinemaSystemResponse;
import com.example.main.service.CinemaSystemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cinema-systems")
@RequiredArgsConstructor
public class CinemaSystemController {

    private final CinemaSystemService cinemaSystemService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CinemaSystemResponse>>> getAllSystems() {
        List<CinemaSystemResponse> list = cinemaSystemService.getAllSystems();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách hệ thống rạp thành công", list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CinemaSystemResponse>> getSystemById(@PathVariable Long id) {
        CinemaSystemResponse response = cinemaSystemService.getSystemById(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin hệ thống rạp thành công", response));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<CinemaSystemResponse>> createSystem(
            @Valid @RequestBody CinemaSystemRequest request) {
        CinemaSystemResponse created = cinemaSystemService.createSystem(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo hệ thống rạp thành công", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<CinemaSystemResponse>> updateSystem(
            @PathVariable Long id,
            @Valid @RequestBody CinemaSystemRequest request) {
        CinemaSystemResponse updated = cinemaSystemService.updateSystem(id, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật hệ thống rạp thành công", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<Void>> deleteSystem(@PathVariable Long id) {
        cinemaSystemService.deleteSystem(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa hệ thống rạp thành công"));
    }
}
