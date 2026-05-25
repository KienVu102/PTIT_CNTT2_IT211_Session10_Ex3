package com.example.session10_ex3.service;

import com.example.session10_ex3.dto.InventoryRequestDTO;
import com.example.session10_ex3.dto.KeeperDTO;
import com.example.session10_ex3.dto.ProductDTO;
import com.example.session10_ex3.exception.BusinessException;
import com.example.session10_ex3.model.Product;
import com.example.session10_ex3.model.WarehouseKeeper;
import com.example.session10_ex3.repository.ProductRepository;
import com.example.session10_ex3.repository.WarehouseKeeperRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class InventoryService {

    private final ProductRepository productRepository;
    private final WarehouseKeeperRepository keeperRepository;

    public InventoryService(ProductRepository productRepository,
                            WarehouseKeeperRepository keeperRepository) {
        this.productRepository = productRepository;
        this.keeperRepository = keeperRepository;
    }

    @Transactional
    public Product createProduct(ProductDTO dto) {
        log.info("Bắt đầu khởi tạo sản phẩm mới. Tên: {}, SKU: {}, Số lượng: {}", dto.getName(), dto.getSku(), dto.getQuantity());
        try {
            Product product = new Product();
            product.setName(dto.getName());
            product.setQuantity(dto.getQuantity());
            product.setSku(dto.getSku());
            Product savedProduct = productRepository.save(product);
            log.info("Khởi tạo sản phẩm thành công! ID: {}, SKU: {}", savedProduct.getId(), savedProduct.getSku());
            return savedProduct;
        } catch (DataAccessException e) {
            log.error("Lỗi hệ thống (DataAccessException) khi tạo sản phẩm SKU: {}: {}", dto.getSku(), e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Lỗi hệ thống khi tạo sản phẩm: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Transactional
    public WarehouseKeeper createKeeper(KeeperDTO dto) {
        log.info("Bắt đầu khởi tạo nhân viên kho mới. Họ tên: {}, Mã NV: {}", dto.getFullName(), dto.getStaffCode());
        try {
            WarehouseKeeper keeper = new WarehouseKeeper();
            keeper.setFullName(dto.getFullName());
            keeper.setStaffCode(dto.getStaffCode());
            WarehouseKeeper savedKeeper = keeperRepository.save(keeper);
            log.info("Khởi tạo nhân viên kho thành công! ID: {}, Mã NV: {}", savedKeeper.getId(), savedKeeper.getStaffCode());
            return savedKeeper;
        } catch (DataAccessException e) {
            log.error("Lỗi hệ thống (DataAccessException) khi tạo nhân viên kho: {}", e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Lỗi hệ thống khi tạo nhân viên kho: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Transactional
    public Product importProduct(InventoryRequestDTO dto) {
        String sku = dto.getSku();
        Long qty = dto.getQuantity();
        Long keeperId = dto.getKeeperId();

        log.info("Bắt đầu NHẬP KHO. SKU: {}, Số lượng nhập: {}, Nhân viên kho ID: {}", sku, qty, keeperId);

        try {
            WarehouseKeeper keeper = keeperRepository.findById(keeperId)
                    .orElseThrow(() -> {
                        String msg = "Không tìm thấy nhân viên kho với ID: " + keeperId;
                        log.warn("Lỗi nghiệp vụ (WARN): {}", msg);
                        return new BusinessException(msg);
                    });

            Product product = productRepository.findBySku(sku)
                    .orElseThrow(() -> {
                        String msg = "Không tìm thấy sản phẩm với mã SKU: " + sku;
                        log.warn("Lỗi nghiệp vụ (WARN): {}", msg);
                        return new BusinessException(msg);
                    });

            Long oldQty = product.getQuantity();
            Long newQty = oldQty + qty;
            product.setQuantity(newQty);
            Product savedProduct = productRepository.save(product);

            log.info("NHẬP KHO thành công! SKU: {}, Nhân viên: {} ({}). Tồn kho cũ: {}, Nhập thêm: {}, Tồn kho mới: {}",
                    sku, keeper.getFullName(), keeper.getStaffCode(), oldQty, qty, newQty);

            return savedProduct;
        } catch (BusinessException e) {
            throw e;
        } catch (DataAccessException e) {
            log.error("Lỗi hệ thống (DataAccessException) khi nhập kho SKU: {}: {}", sku, e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Lỗi hệ thống khi nhập kho SKU: {}: {}", sku, e.getMessage(), e);
            throw e;
        }
    }

    @Transactional
    public void exportProduct(InventoryRequestDTO dto) {
        String sku = dto.getSku();
        Long qty = dto.getQuantity();
        Long keeperId = dto.getKeeperId();

        log.info("Bắt đầu XUẤT KHO. SKU: {}, Số lượng xuất: {}, Nhân viên kho ID: {}", sku, qty, keeperId);

        try {
            WarehouseKeeper keeper = keeperRepository.findById(keeperId)
                    .orElseThrow(() -> {
                        String msg = "Không tìm thấy nhân viên kho với ID: " + keeperId;
                        log.warn("Lỗi nghiệp vụ (WARN): {}", msg);
                        return new BusinessException(msg);
                    });

            Product product = productRepository.findBySku(sku)
                    .orElseThrow(() -> {
                        String msg = "Không tìm thấy sản phẩm với mã SKU: " + sku;
                        log.warn("Lỗi nghiệp vụ (WARN): {}", msg);
                        return new BusinessException(msg);
                    });

            if (product.getQuantity() < qty) {
                throw new IllegalArgumentException("Số lượng xuất hàng vượt quá tồn kho hiện tại!");
            }

            int rowsUpdated = productRepository.decreaseQuantityBySku(sku, qty);

            if (rowsUpdated == 0) {
                throw new IllegalArgumentException("Số lượng xuất hàng vượt quá tồn kho hiện tại!");
            }

            log.info("XUẤT KHO thành công! SKU: {}, Nhân viên: {} ({}). Tồn kho cũ: {}, Xuất ra: {}, Tồn kho mới: {}",
                    sku, keeper.getFullName(), keeper.getStaffCode(), product.getQuantity(), qty, product.getQuantity() - qty);

        } catch (IllegalArgumentException e) {
            log.warn("Lỗi nghiệp vụ xuất kho (WARN): {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            throw e;
        } catch (DataAccessException e) {
            log.error("Lỗi hệ thống (DataAccessException) khi xuất kho SKU: {}: {}", sku, e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Lỗi hệ thống khi xuất kho SKU: {}: {}", sku, e.getMessage(), e);
            throw e;
        }
    }

    public List<Product> getLowStockProducts() {
        log.info("Bắt đầu kiểm kê kho: Lọc sản phẩm có tồn kho nguy hiểm (quantity < 5)");
        try {
            List<Product> lowStockProducts = productRepository.findLowStockProducts();

            if (lowStockProducts.isEmpty()) {
                log.info("Kiểm kê kho hoàn tất: Không có sản phẩm nào ở mức tồn kho nguy hiểm.");
            } else {
                log.warn("CẢNH BÁO KIỂM KÊ KHO: Có {} sản phẩm ở mức tồn kho nguy hiểm (< 5)!", lowStockProducts.size());
                for (Product p : lowStockProducts) {
                    log.warn("  -> SKU: {}, Tên: {}, Tồn kho còn: {}", p.getSku(), p.getName(), p.getQuantity());
                }
            }

            return lowStockProducts;
        } catch (DataAccessException e) {
            log.error("Lỗi hệ thống (DataAccessException) khi kiểm kê kho: {}", e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Lỗi hệ thống khi kiểm kê kho: {}", e.getMessage(), e);
            throw e;
        }
    }
}
