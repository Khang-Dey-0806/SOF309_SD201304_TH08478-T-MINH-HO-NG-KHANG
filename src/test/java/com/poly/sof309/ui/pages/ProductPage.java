package com.poly.sof309.ui.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * ProductPage - Page Object đại diện cho trang Quản lý Sản phẩm
 * Bao gồm cả Form thêm/sửa sản phẩm (product_form.jsp) và Bảng danh sách sản phẩm (product.jsp).
 * Hỗ trợ các thao tác CRUD: Thêm sản phẩm, Tìm kiếm, Kiểm tra sự xuất hiện trong bảng.
 * Sử dụng WebDriverWait xử lý bất đồng bộ, loại bỏ hoàn toàn Thread.sleep().
 */
public class ProductPage extends BasePage {

    // ==========================================
    // 1. LOCATORS - FORM NHẬP LIỆU (product_form.jsp)
    // ==========================================
    private final By productNameInput      = By.name("tenSP");
    private final By priceInput            = By.name("giaThanh");
    private final By quantityInput         = By.name("soLuong");
    private final By categorySelect        = By.name("maDM");
    private final By discountSelect        = By.name("maKM");
    private final By originInput           = By.name("nguonGoc");
    private final By imageUrlInput         = By.id("urlHinhAnh");
    private final By descriptionTextarea   = By.name("moTa");
    private final By statusCheckbox        = By.id("trangThai");
    private final By submitButton          = By.cssSelector("button[type='submit'], form .btn-primary");
    private final By cancelButton          = By.xpath("//a[contains(@href, 'EmployeeSanphamServlet') or contains(text(), 'Hủy')]");

    // ==========================================
    // 2. LOCATORS - DANH SÁCH & TÌM KIẾM (product.jsp)
    // ==========================================
    private final By addNewButton          = By.xpath("//a[contains(@href, 'action=add') or contains(text(), 'Thêm')]");
    private final By searchKeywordInput    = By.name("keyword");
    private final By searchButton          = By.cssSelector(".search-box button, button.btn-secondary");
    private final By productTable          = By.tagName("table");
    private final By productTableRows      = By.cssSelector("table tbody tr, table tr");
    private final By alertMessage          = By.cssSelector(".alert-success, .alert, div[style*='color:green']");

    // ==========================================
    // 3. CONSTRUCTOR
    // ==========================================
    public ProductPage(WebDriver driver) {
        super(driver);
    }

    // ==========================================
    // 4. ACTIONS - FORM THÊM MỚI / CHỈNH SỬA
    // ==========================================

    /**
     * Mở form thêm sản phẩm
     */
    public ProductPage openAddForm(String baseUrl) {
        String ext = baseUrl.startsWith("file:") ? ".html" : ".jsp";
        String url = baseUrl.endsWith("/") ? baseUrl + "employee/product_form" + ext : baseUrl + "/employee/product_form" + ext;
        navigateTo(url);
        waitForVisibility(productNameInput);
        return this;
    }

    public ProductPage openProductList(String baseUrl) {
        String ext = baseUrl.startsWith("file:") ? ".html" : ".jsp";
        String url = baseUrl.endsWith("/") ? baseUrl + "employee/product" + ext : baseUrl + "/employee/product" + ext;
        navigateTo(url);
        waitForPresence(productTable);
        return this;
    }

    public ProductPage enterProductName(String name) {
        type(productNameInput, name);
        return this;
    }

    public ProductPage enterPrice(String price) {
        type(priceInput, price);
        return this;
    }

    public ProductPage enterQuantity(String quantity) {
        type(quantityInput, quantity);
        return this;
    }

    public ProductPage selectCategoryByValue(String value) {
        selectByValue(categorySelect, value);
        return this;
    }

    public ProductPage enterOrigin(String origin) {
        type(originInput, origin);
        return this;
    }

    public ProductPage enterImageUrl(String url) {
        type(imageUrlInput, url);
        return this;
    }

    public ProductPage enterDescription(String desc) {
        type(descriptionTextarea, desc);
        return this;
    }

    public ProductPage setStatus(boolean active) {
        setCheckbox(statusCheckbox, active);
        return this;
    }

    public void clickSubmit() {
        click(submitButton);
    }

    public void clickCancel() {
        click(cancelButton);
    }

    /**
     * Điền thông tin tạo mới sản phẩm trọn gói
     */
    public void createProduct(String name, String price, String quantity, String origin, String desc) {
        enterProductName(name);
        enterPrice(price);
        enterQuantity(quantity);
        if (origin != null && !origin.isEmpty()) {
            enterOrigin(origin);
        }
        if (desc != null && !desc.isEmpty()) {
            enterDescription(desc);
        }
        clickSubmit();
    }

    // ==========================================
    // 5. ACTIONS - BẢNG DANH SÁCH & TÌM KIẾM
    // ==========================================

    public void clickAddNewButton() {
        click(addNewButton);
    }

    public void searchProduct(String keyword) {
        type(searchKeywordInput, keyword);
        click(searchButton);
    }

    /**
     * Đếm tổng số dòng sản phẩm trong bảng
     */
    public int getProductRowCount() {
        if (!isDisplayed(productTable)) {
            return 0;
        }
        List<WebElement> rows = findElements(productTableRows);
        return Math.max(0, rows.size() - 1); // Trừ hàng header <th> nếu có
    }

    /**
     * Kiểm tra tên sản phẩm có hiển thị trong bảng không
     */
    public boolean isProductPresentInTable(String productName) {
        By productCell = By.xpath("//table//td[contains(text(), '" + productName + "')]");
        return isDisplayed(productCell);
    }

    public boolean isFormDisplayed() {
        return isDisplayed(productNameInput);
    }
}
