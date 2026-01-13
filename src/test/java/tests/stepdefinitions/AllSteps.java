package tests.stepdefinitions;

import core.pages.CartPage;
import core.pages.LoginPage;
import core.pages.PLPPage;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class AllSteps {
    WebDriver driver;
    LoginPage loginPage;
    PLPPage plpPage;
    CartPage cartPage;

    @Before
    public void setup() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();

        loginPage = new LoginPage(driver);
        plpPage = new PLPPage(driver);
        cartPage = new CartPage(driver);
    }

    @Given("User performs registration")
    public void test1() { loginPage.createAccount(); }

    @Given("User performs login with created credentials")
    public void test2() { loginPage.signIn(); }

    @Given("User checks hover style on Women page")
    public void test3() { plpPage.verifyHover(); }

    @Given("User checks sale styles")
    public void test4() { plpPage.verifySale(); }

    @Given("User filters Men products")
    public void test5() { plpPage.verifyFilters(); }

    // --- KORRIGJIMI PER TEST 6 ---
    @Given("User sorts and uses wishlist")
    public void test6() {
        // 1. Bejme Login (Kusht i domosdoshem per Wishlist)
        loginPage.forceLogin();

        // 2. Vazhdojme me testin e Wishlist
        plpPage.verifySortAndWishlist();
    }

    @Given("User manages shopping cart")
    public void test7() { cartPage.verifyCartMath(); }

    @Given("User empties the cart")
    public void test8() { cartPage.emptyCart(); }

    @After
    public void tearDown() {
        if(driver != null) driver.quit();
    }
}