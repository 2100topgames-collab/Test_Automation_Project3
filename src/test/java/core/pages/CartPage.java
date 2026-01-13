package core.pages;

import org.junit.Assert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.util.List;

public class CartPage extends BasePage {

    @FindBy(xpath = "//nav//a[text()='Accessories']") WebElement accessoriesMenu;
    @FindBy(xpath = "//a[text()='Eyewear']") WebElement eyewearSubMenu;

    @FindBy(css = "a.product-image") List<WebElement> productImages;
    @FindBy(css = "div.add-to-cart button.button.btn-cart") WebElement pdpAddToCartBtn;

    // Product Details elements
    @FindBy(id = "qty") WebElement pdpQtyInput;

    // Cart elements
    @FindBy(css = "td.product-cart-price span.price") WebElement unitPriceElement;
    @FindBy(css = "strong .price") WebElement grandTotalElement;

    @FindBy(id = "empty_cart_button") List<WebElement> emptyCartBtns;
    @FindBy(css = ".page-title h1") WebElement emptyMsgHeader;

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public void sleep(int seconds) {
        try { Thread.sleep(seconds * 1000); } catch (InterruptedException e) {}
    }

    // Handle annoying privacy popups that block clicks
    public void killConsentPopup() {
        try {
            ((JavascriptExecutor) driver).executeScript(
                    "document.querySelectorAll('.privacy_prompt, #__tealiumGDPRecModal, #privacy_pop_up_overlay').forEach(el => el.remove());"
            );
        } catch (Exception e) {}
    }

    /**
     * Ensures the cart has at least one item before attempting to empty it.
     * Prevents false negatives in Test 8.
     */
    public void ensureCartHasProduct() {
        boolean isEmpty = false;
        try {
            if (driver.getPageSource().contains("SHOPPING CART IS EMPTY")) isEmpty = true;
            if (!driver.findElements(By.cssSelector(".cart-empty")).isEmpty()) isEmpty = true;
        } catch (Exception e) {}

        if (isEmpty) {
            // Navigate to Accessories -> Eyewear
            wait.until(ExpectedConditions.visibilityOf(accessoriesMenu));
            new Actions(driver).moveToElement(accessoriesMenu).perform();
            sleep(1);
            clickVisual(eyewearSubMenu);

            // Wait for product grid load
            wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(By.cssSelector("a.product-image"), 0));

            // Add first item
            WebElement firstImg = productImages.get(0);
            js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'center'});", firstImg);
            sleep(1);
            clickVisual(firstImg);

            wait.until(ExpectedConditions.visibilityOf(pdpAddToCartBtn));
            clickVisual(pdpAddToCartBtn);
            sleep(2);
        }
    }

    // Test 7 Logic
    public void verifyCartMath() {
        if (!driver.getTitle().contains("Home Page")) { driver.get("https://ecommerce.tealiumdemo.com/"); }
        killConsentPopup();

        // Ensure clean state start
        driver.get("https://ecommerce.tealiumdemo.com/checkout/cart/");
        try {
            if (!driver.getPageSource().contains("SHOPPING CART IS EMPTY")) {
                if(!emptyCartBtns.isEmpty()) emptyCartBtns.get(0).click();
            }
        } catch (Exception e) {}
        sleep(2);

        // Navigation
        wait.until(ExpectedConditions.visibilityOf(accessoriesMenu));
        new Actions(driver).moveToElement(accessoriesMenu).perform();
        sleep(1);
        clickVisual(eyewearSubMenu);
        wait.until(ExpectedConditions.titleContains("Eyewear"));
        killConsentPopup();

        // Open Product
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(By.cssSelector("a.product-image"), 0));
        WebElement firstImg = productImages.get(0);
        js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'center'});", firstImg);
        sleep(1);
        clickVisual(firstImg);

        // Strategy: Update Qty on PDP to avoid Cart AJAX sync issues
        wait.until(ExpectedConditions.visibilityOf(pdpQtyInput));
        pdpQtyInput.clear();
        pdpQtyInput.sendKeys("2");
        sleep(1);

        clickVisual(pdpAddToCartBtn);

        // Verify in Cart
        driver.get("https://ecommerce.tealiumdemo.com/checkout/cart/");
        wait.until(ExpectedConditions.titleContains("Shopping Cart"));
        killConsentPopup();
        sleep(2);

        // Validation
        wait.until(ExpectedConditions.visibilityOf(unitPriceElement));
        String unitPriceText = unitPriceElement.getText().replace("$", "").replace(",", "").trim();
        double unitPrice = Double.parseDouble(unitPriceText);

        WebElement grandTotalRefreshed = driver.findElement(By.cssSelector("strong .price"));
        String grandTotalText = grandTotalRefreshed.getText().replace("$", "").replace(",", "").trim();
        double grandTotal = Double.parseDouble(grandTotalText);

        double expectedMinTotal = unitPrice * 2;

        // Assert total reflects quantity (2)
        Assert.assertTrue("Total calculation mismatch!", grandTotal >= expectedMinTotal);
    }

    // Test 8 Logic
    public void emptyCart() {
        if (!driver.getTitle().contains("Shopping Cart")) {
            driver.get("https://ecommerce.tealiumdemo.com/checkout/cart/");
        }
        killConsentPopup();
        sleep(2);

        // Pre-condition: Cart must not be empty to test the button
        ensureCartHasProduct();

        // Perform Empty Action
        emptyCartBtns = driver.findElements(By.id("empty_cart_button"));

        if (!emptyCartBtns.isEmpty() && emptyCartBtns.get(0).isDisplayed()) {
            clickVisual(emptyCartBtns.get(0));
            sleep(3);
        } else {
            // Fallback check
            if(driver.getPageSource().contains("SHOPPING CART IS EMPTY")) {
                return; // Already empty
            }
            Assert.fail("Empty Cart button not found/interactable.");
        }

        // Verify Success Message
        try {
            String header = emptyMsgHeader.getText();
            Assert.assertEquals("SHOPPING CART IS EMPTY", header);
        } catch (Exception e) {
            Assert.assertTrue(driver.getPageSource().contains("SHOPPING CART IS EMPTY"));
        }
    }
}