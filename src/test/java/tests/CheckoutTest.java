package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.CheckoutPage;
import pages.InventoryPage;
import pages.LoginPage;

public class CheckoutTest extends BaseTest {

    @Test
    public void testCompleteCheckoutFlow() {
        // 1. Đăng nhập
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.login("standard_user", "secret_sauce");

        // 2. Thêm sản phẩm và vào giỏ hàng
        InventoryPage inventoryPage = new InventoryPage(getDriver());
        inventoryPage.addBackpackToCart();
        inventoryPage.goToCart();

        // 3. Bấm Checkout
        CartPage cartPage = new CartPage(getDriver());
        cartPage.clickCheckout();

        // 4. Điền thông tin và hoàn tất đơn hàng
        CheckoutPage checkoutPage = new CheckoutPage(getDriver());
        checkoutPage.fillInformation("Huy", "Ho", "700000");
        checkoutPage.clickFinish();

        // 5. Kiểm tra thông báo đặt hàng thành công
        Assert.assertEquals(checkoutPage.getSuccessMessage(), "Thank you for your order!", "Đặt hàng không thành công!");
    }
}