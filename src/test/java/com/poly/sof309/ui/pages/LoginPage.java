package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * LoginPage - Page Object đại diện cho trang Đăng nhập (/login.jsp)
 * Quản lý toàn bộ By Locator và các hành vi (Action) trên giao diện đăng nhập.
 * Tuyệt đối không dùng Thread.sleep(), tương tác thông qua WebDriverWait từ BasePage.
 */
public class LoginPage extends BasePage {

    // ==========================================
    // 1. LOCATORS (Quản lý phần tử theo ID/Name/CSS/XPath)
    // ==========================================
    private final By usernameInput     = By.name("username");
    private final By passwordInput     = By.name("password");
    private final By rememberCheckbox  = By.name("remember");
    private final By loginButton       = By.cssSelector("form button.btn, button.btn");
    private final By registerLink      = By.xpath("//a[contains(@href, 'register.jsp') or contains(text(), 'Đăng ký ngay')]");
    private final By forgotPasswordLink = By.xpath("//a[contains(@href, 'forgot-password.jsp') or contains(text(), 'Quên mật khẩu')]");
    private final By errorMessage      = By.cssSelector(".alert-danger, .error, div[style*='color:red'], p[style*='color:red']");
    private final By pageHeading       = By.xpath("//div[contains(@class,'form')]//h2 | //div[contains(@class,'login')] | //title");

    // ==========================================
    // 2. CONSTRUCTOR
    // ==========================================
    public LoginPage(WebDriver driver) {
        super(driver);
    }

    // ==========================================
    // 3. ACTIONS (Hành vi người dùng trên trang)
    // ==========================================

    /**
     * Mở trang đăng nhập
     */
    public LoginPage open(String baseUrl) {
        String ext = baseUrl.startsWith("file:") ? ".html" : ".jsp";
        String url = baseUrl.endsWith("/") ? baseUrl + "login" + ext : baseUrl + "/login" + ext;
        navigateTo(url);
        waitForVisibility(usernameInput);
        return this;
    }

    /**
     * Nhập tài khoản/email/sđt
     */
    public LoginPage enterUsername(String username) {
        type(usernameInput, username);
        return this;
    }

    /**
     * Nhập mật khẩu
     */
    public LoginPage enterPassword(String password) {
        type(passwordInput, password);
        return this;
    }

    /**
     * Chọn hoặc bỏ chọn Ghi nhớ đăng nhập
     */
    public LoginPage setRemember(boolean remember) {
        setCheckbox(rememberCheckbox, remember);
        return this;
    }

    /**
     * Nhấn nút Đăng nhập
     */
    public void clickLogin() {
        click(loginButton);
    }

    /**
     * Luồng đăng nhập tổng hợp (điền thông tin và bấm nút)
     */
    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    /**
     * Nhấn chuyển sang trang Đăng ký
     */
    public void clickRegister() {
        click(registerLink);
    }

    /**
     * Nhấn chuyển sang trang Quên mật khẩu
     */
    public void clickForgotPassword() {
        click(forgotPasswordLink);
    }

    /**
     * Lấy thông báo lỗi nếu có
     */
    public String getErrorMessage() {
        if (isDisplayed(errorMessage)) {
            return getText(errorMessage);
        }
        return "";
    }

    /**
     * Kiểm tra thông báo lỗi có hiển thị hay không
     */
    public boolean isErrorMessageDisplayed() {
        return isDisplayed(errorMessage);
    }

    /**
     * Kiểm tra ô username có đang hiển thị
     */
    public boolean isUsernameInputDisplayed() {
        return isDisplayed(usernameInput);
    }

    /**
     * Lấy giá trị hiện tại trong ô username
     */
    public String getUsernameValue() {
        return getAttribute(usernameInput, "value");
    }
}
