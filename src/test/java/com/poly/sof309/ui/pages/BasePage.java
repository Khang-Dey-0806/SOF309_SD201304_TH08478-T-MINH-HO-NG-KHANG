package com.poly.sof309.ui.pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * BasePage - Lớp cơ sở cho toàn bộ mô hình Page Object Model (POM)
 * Tuân thủ quy chuẩn kiểm thử Tuần 3:
 * 1. Quản lý WebDriver và WebDriverWait tập trung
 * 2. Xử lý bất đồng bộ triệt để bằng WebDriverWait, tuyệt đối không dùng Thread.sleep()
 * 3. Đóng gói các thao tác tương tác DOM chuẩn xác (click, type, wait, select)
 */
public abstract class BasePage {

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected Duration defaultTimeout = Duration.ofSeconds(10);

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, defaultTimeout);
    }

    public BasePage(WebDriver driver, Duration timeout) {
        this.driver = driver;
        this.defaultTimeout = timeout;
        this.wait = new WebDriverWait(driver, timeout);
    }

    /**
     * Mở đường dẫn URL
     */
    public void navigateTo(String url) {
        driver.get(url);
    }

    /**
     * Chờ phần tử xuất hiện và hiển thị trên DOM (Visibility)
     */
    protected WebElement waitForVisibility(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Chờ phần tử có thể click được (Clickable)
     */
    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Chờ phần tử có mặt trong DOM (Presence)
     */
    protected WebElement waitForPresence(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    /**
     * Nhấp chuột vào phần tử sau khi đã sẵn sàng (WebDriverWait)
     */
    protected void click(By locator) {
        waitForClickable(locator).click();
    }

    /**
     * Xóa nội dung cũ và nhập dữ liệu vào ô input (WebDriverWait)
     */
    protected void type(By locator, String text) {
        WebElement element = waitForVisibility(locator);
        element.clear();
        if (text != null) {
            element.sendKeys(text);
        }
    }

    /**
     * Lấy chuỗi văn bản của phần tử sau khi hiển thị
     */
    protected String getText(By locator) {
        return waitForVisibility(locator).getText().trim();
    }

    /**
     * Lấy giá trị thuộc tính (attribute) của phần tử
     */
    protected String getAttribute(By locator, String attributeName) {
        return waitForPresence(locator).getAttribute(attributeName);
    }

    /**
     * Kiểm tra phần tử có đang hiển thị hay không (trả về false nếu không tìm thấy sau thời gian chờ ngắn)
     */
    protected boolean isDisplayed(By locator) {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
            return shortWait.until(ExpectedConditions.visibilityOfElementLocated(locator)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Chọn tùy chọn từ dropdown <select> theo hiển thị văn bản
     */
    protected void selectByVisibleText(By locator, String text) {
        WebElement selectElement = waitForVisibility(locator);
        Select select = new Select(selectElement);
        select.selectByVisibleText(text);
    }

    /**
     * Chọn tùy chọn từ dropdown <select> theo giá trị value
     */
    protected void selectByValue(By locator, String value) {
        WebElement selectElement = waitForVisibility(locator);
        Select select = new Select(selectElement);
        select.selectByValue(value);
    }

    /**
     * Đặt trạng thái checkbox
     */
    protected void setCheckbox(By locator, boolean checked) {
        WebElement checkbox = waitForPresence(locator);
        if (checkbox.isSelected() != checked) {
            checkbox.click();
        }
    }

    /**
     * Lấy danh sách các phần tử theo locator
     */
    protected List<WebElement> findElements(By locator) {
        return wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
    }

    /**
     * Chờ URL chứa chuỗi xác định
     */
    public boolean waitForUrlContains(String fraction) {
        return wait.until(ExpectedConditions.urlContains(fraction));
    }

    /**
     * Chờ tiêu đề trang chứa chuỗi xác định
     */
    public boolean waitForTitleContains(String titleFraction) {
        return wait.until(ExpectedConditions.titleContains(titleFraction));
    }

    /**
     * Lấy URL hiện tại của trình duyệt
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * Lấy tiêu đề trang web hiện tại
     */
    public String getPageTitle() {
        return driver.getTitle();
    }

    /**
     * Cuộn trang đến phần tử bằng JavaScript
     */
    protected void scrollToElement(By locator) {
        WebElement element = waitForPresence(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
    }
}
