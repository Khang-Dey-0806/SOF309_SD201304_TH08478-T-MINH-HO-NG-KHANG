package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * RegisterPage - Page Object đại diện cho trang Đăng ký (/register.jsp)
 * Quản lý toàn bộ By Locator và các hành vi (Action) trên giao diện đăng ký tài khoản.
 * Tương tác an toàn với WebDriverWait, tuân thủ kiến trúc chuẩn POM.
 */
public class RegisterPage extends BasePage {

    // ==========================================
    // 1. LOCATORS
    // ==========================================
    private final By usernameInput        = By.name("username");
    private final By emailInput           = By.name("email");
    private final By fullNameInput        = By.name("fullName");
    private final By phoneInput           = By.name("sdt");
    private final By addressTextarea      = By.name("address");
    private final By passwordInput        = By.name("password");
    private final By confirmPasswordInput = By.name("confirmPassword");
    private final By registerButton       = By.cssSelector("form button.btn, button.btn");
    private final By loginLink            = By.xpath("//a[contains(@href, 'login.jsp') or contains(text(), 'Đăng nhập ngay')]");
    private final By alertMessage         = By.xpath("//div[contains(@style,'color:red')] | //div[contains(@class,'alert-danger')] | //div[contains(@class,'alert')]");

    // ==========================================
    // 2. CONSTRUCTOR
    // ==========================================
    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    // ==========================================
    // 3. ACTIONS
    // ==========================================

    /**
     * Mở trang đăng ký
     */
    public RegisterPage open(String baseUrl) {
        String ext = baseUrl.startsWith("file:") ? ".html" : ".jsp";
        String url = baseUrl.endsWith("/") ? baseUrl + "register" + ext : baseUrl + "/register" + ext;
        navigateTo(url);
        waitForVisibility(usernameInput);
        return this;
    }

    public RegisterPage enterUsername(String username) {
        type(usernameInput, username);
        return this;
    }

    public RegisterPage enterEmail(String email) {
        type(emailInput, email);
        return this;
    }

    public RegisterPage enterFullName(String fullName) {
        type(fullNameInput, fullName);
        return this;
    }

    public RegisterPage enterPhone(String phone) {
        type(phoneInput, phone);
        return this;
    }

    public RegisterPage enterAddress(String address) {
        type(addressTextarea, address);
        return this;
    }

    public RegisterPage enterPassword(String password) {
        type(passwordInput, password);
        return this;
    }

    public RegisterPage enterConfirmPassword(String confirmPassword) {
        type(confirmPasswordInput, confirmPassword);
        return this;
    }

    public void clickRegister() {
        click(registerButton);
    }

    /**
     * Thực hiện luồng đăng ký tài khoản đầy đủ
     */
    public void register(String username, String email, String fullName, String phone,
                         String address, String password, String confirmPassword) {
        enterUsername(username);
        enterEmail(email);
        enterFullName(fullName);
        enterPhone(phone);
        enterAddress(address);
        enterPassword(password);
        enterConfirmPassword(confirmPassword);
        clickRegister();
    }

    /**
     * Nhấn link chuyển về trang Đăng nhập
     */
    public void clickLoginLink() {
        click(loginLink);
    }

    /**
     * Lấy thông báo lỗi hoặc thông báo kết quả trả về
     */
    public String getMessageText() {
        if (isDisplayed(alertMessage)) {
            return getText(alertMessage);
        }
        return "";
    }

    public boolean isMessageDisplayed() {
        return isDisplayed(alertMessage);
    }

    public boolean isFormReady() {
        return isDisplayed(usernameInput) && isDisplayed(registerButton);
    }
}
