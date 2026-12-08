package com.poly.sof309.ui.tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.poly.sof309.ui.pages.ProductPage;

/**
 * CrudTest - Kịch bản kiểm thử luồng nghiệp vụ CRUD sản phẩm
 * Khẳng định yêu cầu Tuần 3: Tự động điền form thêm 1 bản ghi mới và assert kết quả.
 */
public class CrudTest extends BaseTest {

    @Test
    @DisplayName("TC-CRUD-01: Tự động điền form thêm mới 1 bản ghi sản phẩm và xác nhận hiển thị trong danh sách")
    public void testCreateNewProductRecord() {
        ProductPage productPage = new ProductPage(driver);
        productPage.openAddForm(baseUrl);

        String autoProductName = "Màn hình Gaming LG UltraGear 27 inch " + (System.currentTimeMillis() % 10000);
        productPage.createProduct(
            autoProductName,
            "5890000",
            "15",
            "LG Electronics Việt Nam",
            "Màn hình tần số quét 144Hz, tấm nền IPS 1ms"
        );

        // Đợi URL chuyển hướng sau khi hoàn thành thêm mới
        boolean isRedirected = productPage.waitForUrlContains("product");
        assertTrue(isRedirected, "Sau khi tạo mới thành công phải điều hướng về trang danh sách sản phẩm");

        // Kiểm tra bản ghi xuất hiện trong danh sách
        assertTrue(productPage.isProductPresentInTable(autoProductName), 
                   "Bản ghi sản phẩm mới phải hiển thị trong bảng dữ liệu");
    }
}
