package com.example.session10_ex3.controller;

import com.example.session10_ex3.dto.InventoryRequestDTO;
import com.example.session10_ex3.dto.KeeperDTO;
import com.example.session10_ex3.dto.ProductDTO;
import com.example.session10_ex3.exception.BusinessException;
import com.example.session10_ex3.model.Product;
import com.example.session10_ex3.model.WarehouseKeeper;
import com.example.session10_ex3.service.InventoryService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@Slf4j
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping("/products")
    public ResponseEntity<?> createProduct(@Valid @RequestBody ProductDTO productDTO, BindingResult bindingResult) {
        log.info("Nhận request POST tạo mới sản phẩm. Dữ liệu: {}", productDTO);

        if (bindingResult.hasErrors()) {
            String errorMsg = bindingResult.getFieldErrors().stream()
                    .map(error -> String.format("%s: %s", error.getField(), error.getDefaultMessage()))
                    .collect(Collectors.joining(", "));
            log.warn("Yêu cầu tạo sản phẩm bị từ chối do vi phạm Validation: {}", errorMsg);
            return ResponseEntity.badRequest().body(errorMsg);
        }

        try {
            Product product = inventoryService.createProduct(productDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(product);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi hệ thống khi tạo sản phẩm");
        }
    }

    @PostMapping("/keepers")
    public ResponseEntity<?> createKeeper(@Valid @RequestBody KeeperDTO keeperDTO, BindingResult bindingResult) {
        log.info("Nhận request POST tạo mới nhân viên kho. Dữ liệu: {}", keeperDTO);

        if (bindingResult.hasErrors()) {
            String errorMsg = bindingResult.getFieldErrors().stream()
                    .map(error -> String.format("%s: %s", error.getField(), error.getDefaultMessage()))
                    .collect(Collectors.joining(", "));
            log.warn("Yêu cầu tạo nhân viên kho bị từ chối do vi phạm Validation: {}", errorMsg);
            return ResponseEntity.badRequest().body(errorMsg);
        }

        try {
            WarehouseKeeper keeper = inventoryService.createKeeper(keeperDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(keeper);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi hệ thống khi tạo nhân viên kho");
        }
    }

    @PostMapping("/inventory/import")
    public ResponseEntity<?> importProduct(@Valid @RequestBody InventoryRequestDTO requestDTO, BindingResult bindingResult) {
        log.info("Nhận request POST nhập kho. Dữ liệu: {}", requestDTO);

        if (bindingResult.hasErrors()) {
            String errorMsg = bindingResult.getFieldErrors().stream()
                    .map(error -> String.format("%s: %s", error.getField(), error.getDefaultMessage()))
                    .collect(Collectors.joining(", "));
            log.warn("Yêu cầu nhập kho bị từ chối do vi phạm Validation: {}", errorMsg);
            return ResponseEntity.badRequest().body(errorMsg);
        }

        try {
            Product product = inventoryService.importProduct(requestDTO);
            Map<String, Object> response = new HashMap<>();
            response.put("status", "SUCCESS");
            response.put("message", "Nhập kho thành công!");
            response.put("product", product);
            return ResponseEntity.ok(response);
        } catch (BusinessException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi hệ thống khi nhập kho: " + e.getMessage());
        }
    }

    @PostMapping("/inventory/export")
    public ResponseEntity<?> exportProduct(@Valid @RequestBody InventoryRequestDTO requestDTO, BindingResult bindingResult) {
        log.info("Nhận request POST xuất kho. Dữ liệu: {}", requestDTO);

        if (bindingResult.hasErrors()) {
            String errorMsg = bindingResult.getFieldErrors().stream()
                    .map(error -> String.format("%s: %s", error.getField(), error.getDefaultMessage()))
                    .collect(Collectors.joining(", "));
            log.warn("Yêu cầu xuất kho bị từ chối do vi phạm Validation: {}", errorMsg);
            return ResponseEntity.badRequest().body(errorMsg);
        }

        try {
            inventoryService.exportProduct(requestDTO);
            Map<String, String> response = new HashMap<>();
            response.put("status", "SUCCESS");
            response.put("message", "Xuất kho thành công!");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (BusinessException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi hệ thống khi xuất kho: " + e.getMessage());
        }
    }

    @GetMapping("/inventory/low-stock")
    public ResponseEntity<?> getLowStockProducts() {
        log.info("Nhận request GET kiểm kê kho - sản phẩm tồn kho nguy hiểm (< 5)");

        try {
            List<Product> lowStockProducts = inventoryService.getLowStockProducts();
            return ResponseEntity.ok(lowStockProducts);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi hệ thống khi kiểm kê kho: " + e.getMessage());
        }
    }
}
