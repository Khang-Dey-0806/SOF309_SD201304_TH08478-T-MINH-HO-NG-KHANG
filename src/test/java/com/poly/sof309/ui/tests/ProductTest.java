package com.poly.sof309.ui.tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.poly.sof309.ui.pages.ProductPage;

/**
 * ProductTest - Kịch bản kiểm thử tự động giao diện Quản lý Sản phẩm (CRUD)
 * Kiểm thử các chức năng: Thêm mới sản phẩm, Tìm kiếm sản phẩm, Điều hướng bảng dữ liệu.
 * Áp dụng Page Object Model (POM) và WebDriverWait loại bỏ hoàn toàn Thread.sleep().
 */
public class ProductTest extends BaseTest {

    @Test
    @DisplayName("TC-PROD-01: Mở form thêm mới sản phẩm thành công")
    public void testOpenAddProductForm() {
        ProductPage productPage = new ProductPage(driver);
        productPage.openAddForm(baseUrl);

        assertTrue(productPage.isFormDisplayed(), "Form thêm sản phẩm phải sẵn sàng nhập liệu");
    }

    @Test
    @DisplayName("TC-PROD-02: Thêm mới sản phẩm thành công và xuất hiện trong bảng danh sách")
    public void testCreateProductSuccess() {
        ProductPage productPage = new ProductPage(driver);
        productPage.openAddForm(baseUrl);

        String newProductName = "Tai nghe Gaming HyperX Cloud " + System.currentTimeMillis() % 1000;
        productPage.createProduct(
            newProductName,
            "1250000",
            "20",
            "Chính hãng Kingston",
            "Tai nghe âm thanh vòm 7.1 cao cấp cho game thủ"
        );

        // Sau khi submit, hệ thống chuyển sang bảng danh sách
        boolean redirectedToList = productPage.waitForUrlContains("product");
        assertTrue(redirectedToList, "Sau khi thêm mới phải chuyển hướng về trang danh sách sản phẩm");
        assertTrue(productPage.isProductPresentInTable(newProductName), "Sản phẩm mới thêm phải xuất hiện trong bảng");
    }

    @Test
    @DisplayName("TC-PROD-03: Tìm kiếm sản phẩm theo từ khóa trên bảng danh sách")
    public void testSearchProduct() {
        ProductPage productPage = new ProductPage(driver);
        productPage.openProductList(baseUrl);

        productPage.searchProduct("Chuột Logitech");

        assertTrue(productPage.isProductPresentInTable("Chuột Logitech G102"), 
                   "Kết quả tìm kiếm phải chứa sản phẩm 'Chuột Logitech G102'");
    }

    @Test
    @DisplayName("TC-PROD-04: Hủy thao tác thêm sản phẩm quay lại trang danh sách")
    public void testCancelAddProduct() {
        ProductPage productPage = new ProductPage(driver);
        productPage.openAddForm(baseUrl);

        productPage.clickCancel();

        boolean redirectedToList = productPage.waitForUrlContains("product") || productPage.waitForUrlContains("action=list");
        assertTrue(redirectedToList, "Khi nhấn Hủy phải quay trở lại trang danh sách");
    }
}
