package core.pages;

import org.junit.Assert;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class LoginPage extends BasePage {

    @FindBy(css = ".skip-link.skip-account") WebElement accountIcon;
    @FindBy(xpath = "//a[contains(@href, 'customer/account/create')]") WebElement registerLink;
    @FindBy(xpath = "//a[contains(@href, 'customer/account/login')]") WebElement loginLink;
    @FindBy(css = "a[title='Log Out']") WebElement logoutLink;

    @FindBy(id = "firstname") WebElement firstNameInput;
    @FindBy(id = "lastname") WebElement lastNameInput;
    @FindBy(id = "email_address") WebElement emailInput;
    @FindBy(id = "password") WebElement passInput;
    @FindBy(id = "confirmation") WebElement confirmPassInput;
    @FindBy(css = "button[title='Register']") WebElement registerBtn;
    @FindBy(xpath = "//li[@class='success-msg']//span") WebElement successMsg;

    @FindBy(id = "email") WebElement loginEmail;
    @FindBy(id = "pass") WebElement loginPass;
    @FindBy(id = "send2") WebElement loginBtn;
    @FindBy(css = "p.hello strong") WebElement welcomeText;

    public static String registeredEmail = "";
    public static String registeredPassword = "Password123!";

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void sleep(int seconds) {
        try { Thread.sleep(seconds * 1000); } catch (InterruptedException e) {}
    }

    public void createAccount() {
        driver.get("https://ecommerce.tealiumdemo.com/");

        clickVisual(accountIcon);
        wait.until(ExpectedConditions.visibilityOf(registerLink));
        clickVisual(registerLink);
        wait.until(ExpectedConditions.titleContains("Create New Customer Account"));

        // PERDORIM typeVisual PER NGADALESIM
        typeVisual(firstNameInput, "Klejvi");
        typeVisual(lastNameInput, "Test");

        if(registeredEmail.isEmpty()) {
            int randomNum = (int)(Math.random() * 10000);
            registeredEmail = "klejvi.polis" + randomNum + "@gmail.com";
        }

        typeVisual(emailInput, registeredEmail);
        typeVisual(passInput, registeredPassword);
        typeVisual(confirmPassInput, registeredPassword);

        clickVisual(registerBtn);

        wait.until(ExpectedConditions.visibilityOf(successMsg));
        Assert.assertTrue("Registration failed!", successMsg.isDisplayed());

        clickVisual(accountIcon);
        wait.until(ExpectedConditions.visibilityOf(logoutLink));
        clickVisual(logoutLink);
        wait.until(ExpectedConditions.titleIs("Tealium Ecommerce Demo"));

        sleep(2);
    }

    public void signIn() {
        if (registeredEmail.isEmpty()) throw new RuntimeException("Data Dependency Error: No registered email found.");

        forceLogin();

        clickVisual(accountIcon);
        wait.until(ExpectedConditions.visibilityOf(logoutLink));
        clickVisual(logoutLink);

        wait.until(ExpectedConditions.titleIs("Tealium Ecommerce Demo"));
        System.out.println("✅ Logout verified.");
        sleep(1);
    }

    public void forceLogin() {
        if(!driver.getCurrentUrl().contains("login")) {
            driver.get("https://ecommerce.tealiumdemo.com/customer/account/login/");
        }

        try {
            if(welcomeText.isDisplayed()) return;
        } catch(Exception e) {}

        wait.until(ExpectedConditions.visibilityOf(loginEmail));

        // PERDORIM typeVisual PER NGADALESIM
        typeVisual(loginEmail, registeredEmail);
        typeVisual(loginPass, registeredPassword);

        clickVisual(loginBtn);

        try {
            wait.until(ExpectedConditions.visibilityOf(welcomeText));
        } catch (Exception e) {}
    }
}