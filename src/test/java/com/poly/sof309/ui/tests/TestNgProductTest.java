package com.poly.sof309.ui.tests;

import static org.testng.Assert.assertTrue;

import org.testng.annotations.Test;

import com.poly.sof309.ui.pages.ProductPage;

public class TestNgProductTest extends TestNgBaseTest {

    @Test(groups = "smoke")
    public void testProductListLoads() {
        ProductPage productPage = new ProductPage(driver);
        productPage.openProductList(baseUrl);

        assertTrue(productPage.getProductRowCount() > 0,
                "The product list should contain at least one product.");
    }

    @Test(groups = "regression", dependsOnMethods = "testProductListLoads")
    public void testSearchProduct() {
        ProductPage productPage = new ProductPage(driver);
        productPage.openProductList(baseUrl);
        productPage.searchProduct("Chuột Logitech");

        assertTrue(productPage.isProductPresentInTable("Chuột Logitech G102"),
                "Search results should include Chuột Logitech G102.");
    }
}
